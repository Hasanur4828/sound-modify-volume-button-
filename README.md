# ভলিউম বাটন (Volume Button)

ফোনের ভলিউম বাটন নষ্ট হলে এই অ্যান্ড্রয়েড অ্যাপ দিয়ে সাউন্ড কমানো-বাড়ানো যায় (অ্যান্ড্রয়েড ৫+)।

**ডাউনলোড:** [apk/VolumeButton.apk](apk/VolumeButton.apk)

## যা আছে
- কল, রিংটোন, গান/ভিডিও, অ্যালার্ম, নোটিফিকেশনের ➖ ➕ ও স্লাইডার
- লাউড, রিং, ভাইব্রেট, সাইলেন্ট
- নোটিফিকেশনে ➕ ➖ বাটন (অ্যাপ না খুলেই)

## আবার বিল্ড করতে (Ubuntu)
```
sudo apt-get install openjdk-17-jdk-headless aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 zip
KS_PASS=your-password bash build.sh
```
নতুন APK পাবেন `out/VolumeButton.apk`-এ। অন্য কী (key) দিয়ে সাইন করলে ফোনে আগের অ্যাপ আনইনস্টল করে নতুনটা দিতে হবে।
