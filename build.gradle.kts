plugins {
    id("com.android.application") version "8.11.1" apply false
    id("com.android.library") version "8.11.1" apply false
    // Nếu CHƯA dùng Firebase, có thể bỏ dòng dưới. Giữ lại nếu bạn đã có google-services.json.
    id("com.google.gms.google-services") version "4.4.2" apply false
}
