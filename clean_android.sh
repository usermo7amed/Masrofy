#!/usr/bin/env bash

set -Eeuo pipefail

# استخدام المسار الممرر، أو المجلد الحالي عند عدم تمرير مسار
SOURCE_DIR="${1:-$PWD}"

# التحقق من الأدوات المطلوبة
for command_name in realpath zip mktemp mv rm du cut; do
    if ! command -v "$command_name" >/dev/null 2>&1; then
        echo "خطأ: الأمر المطلوب غير مثبت: $command_name" >&2
        echo "يمكنك تثبيت أداة zip على Fedora باستخدام:" >&2
        echo "sudo dnf install zip" >&2
        exit 1
    fi
done

# التحقق من أن المسار مجلد صالح
if [ ! -d "$SOURCE_DIR" ]; then
    echo "خطأ: المسار ليس مجلدًا صالحًا:" >&2
    echo "$SOURCE_DIR" >&2
    exit 1
fi

# تحويل المسار إلى مسار مطلق وموثوق
SOURCE_DIR="$(realpath -e -- "$SOURCE_DIR")"
PARENT_DIR="$(dirname -- "$SOURCE_DIR")"
PROJECT_NAME="$(basename -- "$SOURCE_DIR")"

# منع ضغط مجلد النظام الجذر عن طريق الخطأ
if [ "$SOURCE_DIR" = "/" ]; then
    echo "خطأ: لا يمكن استخدام المجلد الجذر / كمجلد مشروع." >&2
    exit 1
fi

# ملف النتيجة النهائية خارج مجلد المشروع
ZIP_FILE="${PARENT_DIR}/${PROJECT_NAME}_source.zip"

# إنشاء ZIP مؤقت بجوار الملف النهائي
# ملف ZIP القديم لن يُحذف إلا بعد نجاح إنشاء الملف الجديد
TEMP_ZIP="$(
    mktemp \
        --tmpdir="$PARENT_DIR" \
        ".${PROJECT_NAME}_source.XXXXXX.zip"
)"

# تنظيف ZIP المؤقت فقط عند الفشل أو إيقاف السكربت
cleanup() {
    if [ -n "${TEMP_ZIP:-}" ] && [ -f "$TEMP_ZIP" ]; then
        rm -f -- "$TEMP_ZIP"
    fi
}

trap cleanup EXIT INT TERM

echo "بدء تجهيز نسخة المصدر للمشروع: $PROJECT_NAME"
echo "مسار المشروع: $SOURCE_DIR"
echo "مسار الملف النهائي: $ZIP_FILE"
echo
echo "جاري قراءة ملفات المشروع وإنشاء ZIP دون تعديل المصدر..."

# الانتقال إلى المشروع حتى تكون المسارات داخل ZIP مرتبة
cd -- "$SOURCE_DIR"
rm -f -- "$TEMP_ZIP"

# ضغط المشروع مباشرة مع استبعاد الملفات غير الضرورية والحساسة
#
# الخيار -q: تشغيل هادئ
# الخيار -r: ضغط المجلدات بشكل متكرر
# الخيار -y: تخزين الروابط الرمزية نفسها دون تتبع محتواها
zip -qry "$TEMP_ZIP" . \
    \
    -x ".git/*" \
    -x "*/.git/*" \
    \
    -x ".gradle/*" \
    -x "*/.gradle/*" \
    -x ".kotlin/*" \
    -x "*/.kotlin/*" \
    \
    -x "build/*" \
    -x "*/build/*" \
    -x ".cxx/*" \
    -x "*/.cxx/*" \
    -x ".externalNativeBuild/*" \
    -x "*/.externalNativeBuild/*" \
    -x "captures/*" \
    -x "*/captures/*" \
    \
    -x ".idea/workspace.xml" \
    -x "*/.idea/workspace.xml" \
    -x ".idea/caches/*" \
    -x "*/.idea/caches/*" \
    -x ".idea/libraries/*" \
    -x "*/.idea/libraries/*" \
    -x ".idea/shelf/*" \
    -x "*/.idea/shelf/*" \
    -x ".idea/httpRequests/*" \
    -x "*/.idea/httpRequests/*" \
    -x ".idea/deploymentTargetDropDown.xml" \
    -x "*/.idea/deploymentTargetDropDown.xml" \
    -x ".idea/deviceManager.xml" \
    -x "*/.idea/deviceManager.xml" \
    -x ".idea/runConfigurations.xml" \
    -x "*/.idea/runConfigurations.xml" \
    \
    -x "local.properties" \
    -x "*/local.properties" \
    -x "*.iml" \
    \
    -x "google-services.json" \
    -x "*/google-services.json" \
    -x "secrets.properties" \
    -x "*/secrets.properties" \
    -x "keystore.properties" \
    -x "*/keystore.properties" \
    -x ".env" \
    -x "*/.env" \
    -x ".env.*" \
    -x "*/.env.*" \
    \
    -x "*.jks" \
    -x "*.keystore" \
    -x "*.p12" \
    -x "*.pfx" \
    -x "*.pem" \
    -x "*.key" \
    \
    -x "*.apk" \
    -x "*.aab" \
    -x "*.ap_" \
    -x "*.dex" \
    -x "*.class" \
    \
    -x "*.log" \
    -x "*.tmp" \
    -x "*.temp" \
    -x "*.swp" \
    -x "*.swo" \
    -x "*~" \
    -x ".DS_Store" \
    -x "*/.DS_Store" \
    -x "Thumbs.db" \
    -x "*/Thumbs.db"

# التحقق من أن ZIP تم إنشاؤه وأنه ليس فارغًا
if [ ! -s "$TEMP_ZIP" ]; then
    echo "خطأ: لم يتم إنشاء ملف ZIP صالح." >&2
    exit 1
fi

# استبدال ZIP القديم فقط بعد نجاح إنشاء النسخة الجديدة
mv -f -- "$TEMP_ZIP" "$ZIP_FILE"

ZIP_SIZE="$(du -h -- "$ZIP_FILE" | cut -f1)"

echo
echo "تمت العملية بنجاح."
echo "الملف المضغوط:"
echo "$ZIP_FILE"
echo "الحجم: $ZIP_SIZE"
echo
echo "ملاحظة: تم استبعاد ملفات الأسرار والتوقيع والإعدادات المحلية."
echo "تم الاحتفاظ بملفات .idea المفيدة، مع استبعاد بيانات الجهاز والعمل المحلية."
