#!/bin/sh
# Script used to collect together and archive the various distributions.

# The MacOS distribution can only be created on a MacOS platform
# but this can be commented out for running this on other platforms.

# The Source distribution is made from the whole Git repository at HEAD, so
# commit your changes first.
#
# The MacOS disk image of the Swift version is built by ../swift/buildRelease.sh.
#
# Optional environment variables for the Java MacOS disk image:
#   SIGN_IDENTITY   Developer ID Application identity (default: keep ad hoc signature)
#   NOTARY_PROFILE  notarytool keychain profile; notarize and staple the image

# Version number, from build.xml.
VERSION=$(sed -n 's/.*name="version" value="\([^"]*\)".*/\1/p' build.xml | head -1)

# Folder holding the original developer's third-party sources.
MYJAVALIB=../../Java/MyJavaLib

# Build the windows distribution.
DEST_FILE_PFX="WingGeometry_${VERSION}_Windows"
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
zip -9 -l -r $DEST_FILE_PFX.zip $DEST_FILE_PFX
cd ..

# Build the Linux distribution.
DEST_FILE_PFX="WingGeometry_${VERSION}_Linux_and_Others"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp dist/WingGeometry.jar $DEST_DIR/.
cp README.txt $DEST_DIR/.
tar -cvzf dist/$DEST_FILE_PFX.tgz -C dist $DEST_FILE_PFX

# Build the source code distribution.
DEST_FILE_PFX="WingGeometry_${VERSION}_Source"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR &>/dev/null
mkdir -p $DEST_DIR
(cd .. && git archive HEAD) | tar -x -C $DEST_DIR
mkdir $DEST_DIR/java/dist
cp dist/WingGeometry.jar $DEST_DIR/java/dist/.
mkdir $DEST_DIR/Third_Party
cp -r $MYJAVALIB/JARs/jscience-4.3 $DEST_DIR/Third_Party/.
rm -rf $DEST_DIR/Third_Party/jscience-4.3/api &>/dev/null
cp -r $MYJAVALIB/JARs/JSR-275_0.9.4_mod $DEST_DIR/Third_Party/.
cp -r $MYJAVALIB/NativeJavaApplicationStub $DEST_DIR/Third_Party/.
cp -r $MYJAVALIB/universal_jre-main $DEST_DIR/Third_Party/.
cp -r $MYJAVALIB/JarBundler-master $DEST_DIR/Third_Party/.
cd dist
rm $DEST_FILE_PFX.zip &>/dev/null
zip -9 -r $DEST_FILE_PFX.zip $DEST_FILE_PFX
cd ..


# Build the MacOS distribution of the Java version.
DEST_FILE_PFX="WingGeometry_Java_${VERSION}_MacOS"
DEST_DIR="dist/"$DEST_FILE_PFX
rm -rf $DEST_DIR dist/$DEST_FILE_PFX.dmg &>/dev/null
mkdir $DEST_DIR
mkdir $DEST_DIR/Licenses
cp Licenses/*.* $DEST_DIR/Licenses/.
cp -R "dist/Wing Geometry (Java).app" "$DEST_DIR/Wing Geometry (Java).app"
ln -s /Applications $DEST_DIR/Applications
cp README.txt $DEST_DIR/.
../scripts/makeDmg.sh $DEST_DIR "Wing Geometry (Java)" dist/$DEST_FILE_PFX.dmg "Wing Geometry (Java).app"
if [ -n "$SIGN_IDENTITY" ]; then
    codesign --force --sign "$SIGN_IDENTITY" --timestamp dist/$DEST_FILE_PFX.dmg
fi
if [ -n "$NOTARY_PROFILE" ]; then
    xcrun notarytool submit dist/$DEST_FILE_PFX.dmg --keychain-profile "$NOTARY_PROFILE" --wait
    xcrun stapler staple dist/$DEST_FILE_PFX.dmg
fi
