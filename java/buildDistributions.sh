#!/bin/sh
# Script used to collect together and archive the various distributions.

# The MacOS distribution can only be created on a MacOS platform
# but this can be commented out for running this on other platforms.

# The Source distribution is made from the Git repository (java/ and
# shared/resources/ at HEAD), so commit your changes first.

# Folder holding the original developer's third-party sources.
MYJAVALIB=../../Java/MyJavaLib

# Build the windows distribution.
DEST_FILE_PFX="WingGeometry_Windows"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp dist/WingGeometry.jar $DEST_DIR/.
cp README.txt $DEST_DIR/.
fold -s $DEST_DIR/README.txt > $DEST_DIR/tmp.txt
unix2dos -n $DEST_DIR/tmp.txt $DEST_DIR/README.txt
rm $DEST_DIR/tmp.txt
cd dist
rm $DEST_FILE_PFX.zip &>/dev/null
zip -9 -l -r $DEST_FILE_PFX $DEST_FILE_PFX
cd ..

# Build the Linux distribution.
DEST_FILE_PFX="WingGeometry_Linux_and_Others"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp dist/WingGeometry.jar $DEST_DIR/.
cp README.txt $DEST_DIR/.
tar -cvzf dist/$DEST_FILE_PFX.tgz -C dist $DEST_FILE_PFX

# Build the source code distribution.
DEST_FILE_PFX="WingGeometry_Source"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir -p $DEST_DIR
(cd .. && git archive HEAD java shared/resources) | tar -x -C $DEST_DIR
mkdir $DEST_DIR/dist
cp dist/WingGeometry.jar $DEST_DIR/dist/.
mkdir $DEST_DIR/Third_Party
cp -r $MYJAVALIB/JARs/jscience-4.3 $DEST_DIR/Third_Party/.
rm -rf $DEST_DIR/Third_Party/jscience-4.3/api &>/dev/null
cp -r $MYJAVALIB/JARs/JSR-275_0.9.4_mod $DEST_DIR/Third_Party/.
cp -r $MYJAVALIB/NativeJavaApplicationStub $DEST_DIR/Third_Party/.
cp -r $MYJAVALIB/universal_jre-main $DEST_DIR/Third_Party/.
cp -r $MYJAVALIB/JarBundler-master $DEST_DIR/Third_Party/.
cd dist
rm $DEST_FILE_PFX.zip &>/dev/null
zip -9 -r $DEST_FILE_PFX $DEST_FILE_PFX
cd ..


# Build the MacOS distribution.
export DEST_FILE_PFX="WingGeometry_MacOS"
export DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp -r dist/Wing\ Geometry.app $DEST_DIR/Wing\ Geometry.app
cp README.txt $DEST_DIR/.
hdiutil create dist/WingGeometry_tmp.dmg -srcfolder $DEST_DIR -fs HFS+ -format UDRW -volname "Wing Geometry" -ov 
# hdiutil convert dist/WingGeometry_tmp.dmg -format UDBZ -o dist/$DEST_FILE_PFX.dmg
# rm dist/WingGeometry_tmp.dmg

