# AndraxAI - منصة اختبار اختراق ذكية للأندرويد

تطبيق أندرويد كامل يدمج منصة **ANDRAX** للاختبار الاختراق مع **مساعد ذكاء اصطناعي محلي** يعمل بدون إنترنت.

## 🚀 المميزات

### 🤖 مساعد الذكاء الاصطناعي
- **استدلال محلي** عبر ONNX Runtime (يعمل أوفلاين)
- **دعم Ollama** للنماذج الأكبر عند توفر إنترنت
- **نماذج محسنة للهاتف**: Phi-3 Mini, Qwen2 1.5B, Gemma 2B, Llama 3.2 1B, TinyLlama
- **واجهة دردشة تفاعلية** مع سجل المحادثات

### 🛠️ أدوات ANDRAX المدمجة
- **Network Scanning**: nmap, masscan
- **Web App Testing**: sqlmap, nikto, dirb, gobuster, wpscan
- **Exploitation**: metasploit-framework, hydra, john
- **Wireless**: aircrack-ng, bettercap
- **التنفيذ المباشر** لأوامر Termux من واجهة الدردشة

### 📱 تجربة مستخدم أصلية
- **Material 3 Design** مع سمة ANDRAX المخصصة
- **Edge-to-Edge** مع شريط حالة شفاف
- **وضع داكن/فاتح** تلقائي
- **إدخال صوتي** (قيد التطوير)
- **إشعارات** للمهام الطويلة

## 📋 المتطلبات

### للهاتف (Runtime)
- **Android 7.0+** (API 24)
- **ARM64** (arm64-v8a) - معظم الهواتف الحديثة
- **Termux** + **Termux:API** (مثبتان من F-Droid/GitHub)
- **مساحة تخزين**: 2-4 GB للنماذج والأدوات
- **ذاكرة**: 4 GB+ RAM مستحسن

### للبناء (Development)
- **JDK 17** (Temurin/OpenJDK)
- **Android SDK** (API 34, NDK 26)
- **Gradle 8.7+** (مضمن عبر Wrapper)
- **Linux/macOS/Windows** (WSL2 مستحسن)

## ⚡ التثبيت السريع (على الهاتف)

### الطريقة 1: GitHub Actions (أسهل)
1. اذهب إلى [Releases](https://github.com/your-repo/AndraxAI/releases)
2. حمل أحدث `app-release.apk`
3. ثبت على الهاتف وامنح الصلاحيات

### الطريقة 2: البناء المحلي
```bash
# استنسخ المشروع
git clone https://github.com/your-repo/AndraxAI.git
cd AndraxAI

# بناء APK تجريبي
./build-local.sh debug

# أو بناء موقع للإصدار
./build-local.sh release install  # يثبت مباشرة على الجهاز المتصل
```

## 🔧 الإعداد الأولي

### 1. تثبيت Termux و ANDRAX
```bash
# في Termux على الهاتف:
pkg update && pkg upgrade -y
pkg install -y git python3 nodejs rust curl wget
git clone https://github.com/AndraxLinux/Andrax.git ~/Andrax
cd ~/Andrax && chmod +x install.sh && ./install.sh
```

### 2. تحميل نماذج الذكاء الاصطناعي
```bash
# في Termux:
cd ~/AndraxAI/models
# حمل من Hugging Face:
wget https://huggingface.co/microsoft/Phi-3-mini-4k-instruct-gguf/resolve/main/Phi-3-mini-4k-instruct-Q4_K_M.gguf
# أو استخدم التطبيق لتحميل تلقائي (قيد التطوير)
```

### 3. تشغيل Ollama (اختياري للنماذج الكبيرة)
```bash
# في Termux:
curl -fsSL https://ollama.com/install.sh | sh
ollama serve &
ollama pull phi3:mini
ollama pull qwen2:1.5b
```

## 💡 الاستخدام

### أوامر الدردشة الذكية
```
أنت: "افحص شبكة 192.168.1.0/24"
AndraxAI: ينفذ nmap -sS 192.168.1.0/24 ويعرض النتائج

أنت: "!nmap -sV -p 80,443 target.com"
AndraxAI: ينفذ الأمر مباشرة في Termux

أنت: "كيف أستخدم sqlmap؟"
AndraxAI: يشرح مع أمثلة عملية
```

### اختصارات سريعة
- `!command` - تنفيذ أمر Termux مباشرة
- `$command` - تنفيذ مع sudo (إذا متاح)
- `@tool args` - تشغيل أداة ANDRAX محددة

## 🏗️ بنية المشروع

```
AndraxAI/
├── app/
│   ├── src/main/
│   │   ├── java/com/andrax/ai/
│   │   │   ├── MainActivity.kt          # واجهة Compose الرئيسية
│   │   │   ├── MainViewModel.kt         # منطق الحالة
│   │   │   ├── AndraxAIApplication.kt   # تهيئة التطبيق
│   │   │   ├── BootReceiver.kt          # تشغيل تلقائي
│   │   │   ├── ai/
│   │   │   │   ├── AIInferenceService.kt    # ONNX + Ollama
│   │   │   │   ├── ChatMessage.kt           # نموذج البيانات
│   │   │   │   └── ModelManager.kt          # إدارة النماذج
│   │   │   └── termux/
│   │   │       └── TermuxExecutorService.kt # تنفيذ الأوامر
│   │   ├── res/                          # الموارد
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── .github/workflows/build.yml           # CI/CD التلقائي
├── build-local.sh                        # سكريبت البناء المحلي
├── settings.gradle.kts
└── build.gradle.kts
```

## 🔐 بناء موقع للإنتاج (Signed APK)

### 1. إنشاء Keystore
```bash
keytool -genkeypair -v -keystore keystore/release.keystore \
  -alias andraxai -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass YOUR_STORE_PASS -keypass YOUR_KEY_PASS \
  -dname "CN=AndraxAI, OU=Security, O=AndraxAI, L=City, ST=State, C=US"
```

### 2. تعيين متغيرات البيئة (GitHub Secrets)
```bash
KEYSTORE_PATH=keystore/release.keystore
KEYSTORE_PASSWORD=YOUR_STORE_PASS
KEY_ALIAS=andraxai
KEY_PASSWORD=YOUR_KEY_PASS
```

### 3. البناء
```bash
./gradlew assembleRelease
# APK في: app/build/outputs/apk/release/app-release.apk
```

## 🤝 المساهمة

1. Fork المشروع
2. أنشئ branch: `git checkout -b feature/amazing-feature`
3. Commit: `git commit -m 'Add amazing feature'`
4. Push: `git push origin feature/amazing-feature`
5. افتح Pull Request

## 📄 الترخيص

MIT License - راجع [LICENSE](LICENSE) للتفاصيل.

## ⚠️ إخلاء المسؤولية

**هذا أداة تعليمية وأمنية**. الاستخدام على شبكات/أنظمة بدون إذن صريح غير قانوني. المطورون غير مسؤولين عن أي سوء استخدام.

## 🙏 شكر وتقدير

- [ANDRAX](https://github.com/AndraxLinux/Andrax) - منصة الاختبار الاختراق
- [Termux](https://termux.dev/) - بيئة لينكس للأندرويد
- [ONNX Runtime](https://onnxruntime.ai/) - استدلال محلي
- [Ollama](https://ollama.com/) - تشغيل النماذج محلياً
- [Hugging Face](https://huggingface.co/) - مستودع النماذج

---

**مبني بـ ❤️ لمجتمع الأمن السيبراني العربي**