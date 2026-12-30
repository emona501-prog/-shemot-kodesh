mkdir -p out
adb shell wm size 1080x2340; adb shell wm density 480
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
adb install -r android/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb logcat -c
timeout 400 adb shell am instrument -w -e class com.chaiproductions.shemotkodesh.WidgetShots com.chaiproductions.shemotkodesh.test/androidx.test.runner.AndroidJUnitRunner > out/ins.txt 2>&1
adb logcat -d > out/log.txt
for f in $(adb shell ls /data/local/tmp | tr -d '\r' | grep '^w_'); do adb pull /data/local/tmp/$f out/; done
true
