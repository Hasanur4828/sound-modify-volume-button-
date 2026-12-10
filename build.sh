set -e
: "${KS_PASS:?set KS_PASS to your keystore password (6+ characters)}"
cd "$(dirname "$0")"
rm -rf out && mkdir -p out/classes
J=/usr/lib/android-sdk/platforms/android-23/android.jar
javac -nowarn -encoding utf-8 -source 8 -target 8 -bootclasspath /usr/lib/android-sdk/platforms/android-23/android.jar -d out/classes src/com/hasanur/volume/*.java
dalvik-exchange --dex --output=out/classes.dex out/classes
aapt package -f -M AndroidManifest.xml -S res -I $J -F out/unsigned.apk
(cd out && zip -q unsigned.apk classes.dex)
zipalign -f 4 out/unsigned.apk out/aligned.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass "$KS_PASS" -keypass "$KS_PASS" -alias v -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Hasanur
apksigner sign --ks key.jks --ks-pass pass:"$KS_PASS" --out out/VolumeButton.apk out/aligned.apk
apksigner verify --verbose out/VolumeButton.apk
aapt dump badging out/VolumeButton.apk
ls -la out/VolumeButton.apk
