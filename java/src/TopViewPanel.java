/*
 *  TopViewPanel  -- A panel that draws a 2D view (planform) of the wing geometry.
 *
 *  Copyright (C) 2006-2026, Joseph A. Huwaldt
 *
 *  This program is free software; you can redistribute it and/or
 *  modify it under the terms of the GNU General Public License
 *  as published by the Free Software Foundation; either version 2
 *  of the License, or (at your option) any later version.
 *  
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, write to the Free Software
 *  Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.
 *  Or visit:  http://www.gnu.org/licenses/gpl.html
 */

import jahuwaldt.js.ParamTools.AutoParam;
import jahuwaldt.js.ParamTools.Param;
import jahuwaldt.js.ParamTools.ParamDatabase;
import jahuwaldt.tools.math.MathTools;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.text.MessageFormat;
import java.util.Observable;
import java.util.Observer;
import java.util.ResourceBundle;
import javax.measure.unit.SI;
import javax.measure.unit.Unit;
import javax.swing.JPanel;

/**
 * A panel component that draws a top view of the wing geometry.
 *
 * <p> Modified by: Joseph A. Huwaldt </p>
 *
 * @author Joseph A. Huwaldt, Date: January 15, 2006
 * @version November 30, 2026
 */
public class TopViewPanel extends JPanel implements Observer {

    /**
     * The planforms that can be drawn.
     */
    public enum View {
        FULL, EXPOSED, PANEL
    }

    //  Default values for the key parameters.
    private static final float DEFAULT_CR = 1;			//  meters
    private static final float DEFAULT_CT = 1;
    private static final float DEFAULT_SPAN = 4;
    private static final float DEFAULT_SWEEPLE = 0;

    //  The number of pixels or dots per meter (if drawn full scale) (dots/in*in/ft*ft/m).
    private static final float DPM = 72*12/0.3048F;

    //  The resource bundle for this panel's resources.
    private final ResourceBundle resBundle;
    
    //  The current drawing scale.
    private int modelScaleDenom = 100;
    private float scale = DPM/modelScaleDenom;

    //  The pens we are using to draw with.
    //private Stroke thinLine = new BasicStroke(0.00035F*modelScaleDenom);
    private Stroke thickLine = new BasicStroke(0.0007F*modelScaleDenom);
    private final float[] clDash = {0.038F*modelScaleDenom, 0.0032F*modelScaleDenom,
        0.0068F*modelScaleDenom, 0.0032F*modelScaleDenom};
    private Stroke centerLine = new BasicStroke(0.00035F*modelScaleDenom, BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_BEVEL, 1, clDash, 0);

    //  The transformation to apply to the geometry before it is rendered.
    private AffineTransform at = AffineTransform.getScaleInstance(scale, scale);

    //  The geometry we are drawing.
    private final ParamDatabase pdb;

    //  Which planform is being drawn.
    private View view = View.FULL;

    /**
     * Construct a top view of the wings described by the parameters in a database.
     *
     * @param resBundle The resources for this panel.
     * @param pdb       Database containing the wing parameters.
     */
    @SuppressWarnings({"LeakingThisInConstructor", "OverridableMethodCallInConstructor"})
    public TopViewPanel(ResourceBundle resBundle, ParamDatabase pdb) {
        this.resBundle = resBundle;
        this.pdb = pdb;

        //  Link this object an observer of the parameters that affect the drawing.
        for (String label : new String[]{"bw", "Crw", "Ctw", "SweepLEw",
            "Wf", "be/2", "Cb", "Cte", "SweepLEe", "bp", "Crp", "Ctp", "SweepLEp"})
            ((AutoParam)pdb.get(label)).addObserver(this);

        this.setBackground(Color.white);
    }

    /**
     * Set which planform is drawn.
     *
     * @param view The planform to draw.
     */
    public void setView(View view) {
        this.view = view;
        repaint();
    }

    /**
     * This method sets the model drawing scale.
     *
     * @param denom The denominator of the scale factor (e.g.: 100 for 1/100
     * scale).
     */
    private void setScale(int denom) {

        modelScaleDenom = denom;
        scale = DPM/modelScaleDenom;
        //thinLine = new BasicStroke(0.00035F*denom);
        thickLine = new BasicStroke(0.0007F*denom);
        clDash[0] = 0.0038F*denom;
        clDash[1] = 0.0032F*denom;
        clDash[2] = 0.0068F*denom;
        clDash[3] = 0.0032F*denom;
        centerLine = new BasicStroke(0.00035F*denom, BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_BEVEL, 1, clDash, 0);

        at = AffineTransform.getScaleInstance(scale, scale);
    }

    /**
     * Method that returns the denominator of the current model drawing scale.
     * For example, if the current scale is 1/200, then 200 is returned.
     * 
     * @return The denominator of the current drawing scale.
     */
    public int getScale() {
        return modelScaleDenom;
    }

    /**
     * Method that automatically chooses an appropriate scale for drawing the
     * geometry.
     */
    public void autoScale() {
        Dimension size = this.getSize();

        Point2D.Float ul = new Point2D.Float(getMinX(), getMinY());
        Point2D.Float lr = new Point2D.Float(getMaxX(), getMaxY());
        Point2D.Float dest = new Point2D.Float();

        boolean done = false;
        while (!done) {
            //  Zoom in until a point falls outside the view area.
            doZoomIn();
            AffineTransform transform = getTransform(size);

            //  Test to see if we zoomed to far.
            transform.transform(ul, dest);
            if (dest.x<0||dest.x>size.width||dest.y<0||dest.y>size.height)
                done = true;

            else {
                transform.transform(lr, dest);
                if (dest.x<0||dest.x>size.width||dest.y<0||dest.y>size.height)
                    done = true;
            }
        }

        //  Now zoom out until everything is contained in the panel.
        done = false;
        while (!done) {
            doZoomOut();
            AffineTransform transform = getTransform(size);
            done = true;

            //  Test to see if we have zoomed far enough.
            transform.transform(ul, dest);
            if (dest.x<0||dest.x>size.width||dest.y<0||dest.y>size.height)
                done = false;

            else {
                transform.transform(lr, dest);
                if (dest.x<0||dest.x>size.width||dest.y<0||dest.y>size.height)
                    done = false;
            }
        }

    }

    /**
     * Zoom in to the next highest acceptable scale factor.
     */
    private void doZoomIn() {
        int denom = getScale();

        int p10 = (int)(Math.log10(denom)+.1);
        int value = (int)((double)denom/MathTools.pow10(p10));
        switch (value) {
            case 1:
                value = 5;
                --p10;
                break;
            case 2:
                value = 1;
                break;
            default:
                value = 2;
                break;
        }

        denom = (int)(value*MathTools.pow10(p10));
        setScale(denom);
    }

    /**
     * Zoom out to the next lowest acceptable scale factor.
     */
    private void doZoomOut() {

        int denom = getScale();

        int p10 = (int)(Math.log10(denom)+.1);
        int value = (int)((double)denom/MathTools.pow10(p10));
        switch (value) {
            case 1:
                value = 2;
                break;
            case 2:
                value = 5;
                break;
            default:
                value = 1;
                ++p10;
                break;
        }

        denom = (int)(value*MathTools.pow10(p10));
        setScale(denom);
    }

    /**
     * Called automatically by Swing system to paint this component.
     * 
     * @param gc The graphics context into which the component is painted.
     */
    @Override
    public void paintComponent(Graphics gc) {

        // Paint the background
        super.paintComponent(gc);

        //  Scale the geometry to fit.
        autoScale();

        Graphics2D g2 = (Graphics2D)gc;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        //  Draw a string describing the view.
        Dimension size = this.getSize();
        drawViewName(g2, size);

        //  Draw the scale factor.
        drawScaleFactor(g2, size);

        //  Save states that will need to be restored later.
        Stroke saveStroke = g2.getStroke();
        AffineTransform saveXform = g2.getTransform();

        //  Set up drawing transformations.
        AffineTransform transform = getTransform(size);
        g2.transform(transform);

        //  Render the geometry.
        renderWingGeometry(g2);

        //  Draw plane of symmetry line.
        g2.setStroke(centerLine);
        g2.draw(createSymmetryLine());

        //  Be kind, rewind.
        g2.setTransform(saveXform);
        g2.setStroke(saveStroke);
    }

    /**
     * Method that returns an appropriate transformation for this view panel.
     * Typically, this involves a flipping/rotating of the axes and a
     * translation to center the model in the panel.
     */
    private AffineTransform getTransform(Dimension panelSize) {

        //  Get the bounds of our geometry.
        float minSX = getMinX()*scale;
        float maxSX = getMaxX()*scale;
        float minSY = getMinY()*scale;
        float maxSY = getMaxY()*scale;

        //  Create a translation that will center the model in
        //  this panel.
        AffineTransform transform = new AffineTransform();
        transform.translate(panelSize.width/2-(maxSX+minSX)/2, panelSize.height/2-(maxSY+minSY)/2);
        transform.concatenate(at);

        return transform;
    }

    /**
     * Method that returns a line representing the plane of symmetry for this
     * view.
     */
    private Line2D createSymmetryLine() {
        float vlength = getMaxY()-getMinY();
        Line2D line = new Line2D.Float(0, -0.25F*vlength, 0, 1.25F*vlength);
        return line;
    }

    /**
     * Returns the name of the view being drawn.
     */
    private String getViewName() {
        switch (view) {
            case EXPOSED:
                return resBundle.getString("topViewNameExposed");
            case PANEL:
                return resBundle.getString("topViewNamePanel");
            default:
                return resBundle.getString("topViewName");
        }
    }

    /**
     * Draw the planform for the current view. The parts that belong to the view are drawn
     * with a thick solid line and the rest of the full wing with a thin dashed one.
     */
    private void renderWingGeometry(Graphics2D gc) {
        float bo2 = getSpanLength() / 2;
        float cr = getCrLength(), ct = getCtLength(), sweep = getSweepLE();
        GeneralPath right = createPanel(0, 0, bo2, cr, ct, sweep);
        GeneralPath left = createPanel(0, 0, -bo2, cr, ct, sweep);
        Stroke dashed = new BasicStroke(0.00035F * modelScaleDenom, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 10,
                new float[]{0.0015F * modelScaleDenom, 0.0012F * modelScaleDenom}, 0);

        switch (view) {
            case EXPOSED: {
                gc.setStroke(dashed);
                gc.draw(right);
                gc.draw(left);

                //  The sides of the fuselage.
                float w2 = getFuselageWidth() / 2;
                if (w2 > 0) {
                    gc.setStroke(new BasicStroke(0.00035F * modelScaleDenom));
                    float length = getMaxY() - getMinY();
                    float top = getMinY() - 0.15F * length;
                    float bottom = getMaxY() + 0.15F * length;
                    gc.draw(new Line2D.Float(w2, top, w2, bottom));
                    gc.draw(new Line2D.Float(-w2, top, -w2, bottom));
                }

                //  The exposed panels.
                float be2 = value("be/2", SI.METER, bo2 - w2);
                float cb = value("Cb", SI.METER, cr - (cr - ct) * w2 / bo2);
                float cte = value("Cte", SI.METER, ct);
                float sweepE = value("SweepLEe", SI.RADIAN, sweep);
                float xLEb = (float)(w2 * Math.tan(sweepE));
                gc.setStroke(thickLine);
                gc.draw(createPanel(w2, xLEb, w2 + be2, cb, cte, sweepE));
                gc.draw(createPanel(-w2, xLEb, -w2 - be2, cb, cte, sweepE));
                break;
            }

            case PANEL: {
                gc.setStroke(dashed);
                gc.draw(left);
                gc.setStroke(thickLine);
                gc.draw(createPanel(0, 0, value("bp", SI.METER, bo2), value("Crp", SI.METER, cr),
                        value("Ctp", SI.METER, ct), value("SweepLEp", SI.RADIAN, sweep)));
                break;
            }

            default:
                gc.setStroke(thickLine);
                gc.draw(right);
                gc.draw(left);
                break;
        }
    }

    /**
     * Create the outline of one trapezoidal wing panel.
     *
     * @param y0    Spanwise location of the root.
     * @param x0    Longitudinal location of the root leading edge.
     * @param yTip  Spanwise location of the tip.
     * @param cr    Root chord.
     * @param ct    Tip chord.
     * @param sweep Leading edge sweep in radians.
     */
    private static GeneralPath createPanel(float y0, float x0, float yTip, float cr, float ct, float sweep) {
        float xt = x0 + (float)(Math.abs(yTip - y0) * Math.tan(sweep));
        GeneralPath polygon = new GeneralPath(GeneralPath.WIND_EVEN_ODD, 5);
        polygon.moveTo(y0, x0);
        polygon.lineTo(yTip, xt);
        polygon.lineTo(yTip, xt + ct);
        polygon.lineTo(y0, x0 + cr);
        polygon.closePath();
        return polygon;
    }

    /**
     * Method that draws the view name to the bottom of the view.
     */
    private void drawViewName(Graphics2D g2, Dimension size) {

        int w = size.width;
        int h = size.height;
        String name = getViewName();

        FontMetrics metrics = g2.getFontMetrics();
        int width = metrics.stringWidth(name);

        g2.drawString(name, w/2-width/2, h-5);

    }

    /**
     * Method that draws the scale factor (e.g.: 1/200) to the upper right hand
     * corner of the view panel.
     */
    private void drawScaleFactor(Graphics2D g2, Dimension size) {

        int w = size.width;
        //int h = size.height;
        String drawScale = MessageFormat.format(resBundle.getString("topViewScale"), getScale());

        FontMetrics metrics = g2.getFontMetrics();
        int width = metrics.stringWidth(drawScale);
        int height = metrics.getHeight();

        g2.drawString(drawScale, w-20-width, 20+height/2);

    }

    /**
     * Returns true if the parameter has a value.
     */
    private boolean isDefined(String label) {
        return pdb.get(label).isDefined();
    }

    /**
     * Returns the value of a parameter in the specified units, or a default if it is
     * undefined.
     */
    @SuppressWarnings("unchecked")
    private float value(String label, Unit unit, float defaultValue) {
        Param param = pdb.get(label);
        return param.isDefined() ? (float)param.get().doubleValue(unit) : defaultValue;
    }

    /**
     * Returns the fuselage width, or zero if it is not defined.
     */
    private float getFuselageWidth() {
        return value("Wf", SI.METER, 0);
    }

    /**
     * Returns the full wing root chord, estimated from the exposed wing if necessary.
     */
    private float getCrLength() {
        return value("Crw", SI.METER, value("Cb", SI.METER, DEFAULT_CR));
    }

    /**
     * Returns the tip chord.
     */
    private float getCtLength() {
        return value("Ctw", SI.METER, value("Cte", SI.METER, DEFAULT_CT));
    }

    /**
     * Returns the full wing span, estimated from the exposed wing if necessary.
     */
    private float getSpanLength() {
        float span = DEFAULT_SPAN;
        if (isDefined("be/2"))
            span = 2 * value("be/2", SI.METER, 0) + getFuselageWidth();
        return value("bw", SI.METER, span);
    }

    /**
     * Returns the leading edge sweep angle in radians.
     */
    private float getSweepLE() {
        return value("SweepLEw", SI.RADIAN, value("SweepLEe", SI.RADIAN, DEFAULT_SWEEPLE));
    }

    /**
     * Method that returns the minimum Y value in the geometry.
     */
    private float getMinY() {
        float yMin = 0;

        float sweep = getSweepLE();
        if (sweep<0)
            yMin = (float)(getSpanLength()/2*Math.tan(sweep));

        return yMin;
    }

    /**
     * Method that returns the maximum Y value in the geometry.
     */
    private float getMaxY() {
        float yMax = getCrLength();

        float sweep = getSweepLE();
        float xtLE = (float)(getSpanLength()/2*Math.tan(sweep));
        float xtTE = xtLE+getCtLength();    //  Tip trailing edge: uses the TIP chord.
        if (xtTE>yMax)
            yMax = xtTE;

        return yMax;
    }

    /**
     * Method that returns the minimum X value in the geometry.
     */
    private float getMinX() {
        return -getMaxX();
    }

    /**
     * Method that returns the maximum X value in the geometry.
     */
    private float getMaxX() {
        return getSpanLength()/2;
    }

    /**
     * Called automatically by the Observable notification system when one of
     * the parameters this object is dependent on has changed.
     *
     * @param o The object being observed (this object)
     * @param arg The object that this one depends on that has changed.
     */
    @Override
    public void update(Observable o, Object arg) {
        this.repaint();
    }
}
