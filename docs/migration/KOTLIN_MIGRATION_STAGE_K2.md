# مصروفي — Kotlin Migration K2

## الهدف

إدخال قاعدة بيانات Android محلية باستخدام Room 3، مع مسار آمن لاستيراد بيانات النسخة React Native/Expo الحالية بدون استبدال بيانات موجودة أو تنفيذ استيراد جزئي.

## ما تم إنجازه

- Android application module منفصل عن `core`.
- Room 3.0.1 + KSP.
- SQLite bundled driver 2.7.0 لضمان SQLite موحّد بين بيئات الاختبار وAndroid.
- جداول منفصلة للمصروفات، التصنيفات، الميزانيات، الإعدادات، قوالب CSV، أعمدة CSV، وبيانات عملية الاستيراد.
- `LegacyStateJsonImporter` يقرأ شكل `masrofy.v1.state`/JSON backup من Stage 10.
- `LegacyStateRoomMigrator` يستورد داخل write transaction واحدة.
- رفض الاستيراد إذا كانت قاعدة البيانات تحتوي بيانات بالفعل.
- منع تكرار الاستيراد باستخدام SHA-256 للمصدر.
- تحقق بعد الكتابة من عدد المصروفات والتصنيفات وإجمالي المصروفات والرصيد المتاح.
- الاحتفاظ بـ`balanceApplied` كما هو، وعدم إعادة حساب الرصيد أثناء الهجرة.

## قرار مهم بخصوص الترقية المباشرة

النسخة القديمة تستخدم React Native AsyncStorage 2.2.0، وهو تخزين SQLite على Android. هذا لا يعني أن Room يستطيع قراءة قاعدة AsyncStorage مباشرة بأمان؛ مخطط التخزين مملوك للمكتبة وقد يتغير. لذلك K2 لا يفترض أي schema داخلي لـAsyncStorage.

مسار K2 الآمن هو استيراد JSON state/backup من النسخة القديمة. سيتم عمل مسار مستقل لاحقًا لاختبار ترقية مباشرة من بيانات التطبيق القديمة على جهاز Android فعلي، بعد تثبيت الإصدار الفعلي من AsyncStorage schema المستخدم في الـAPK القديم.

## لم يتم إدخاله بعد

- Compose UI.
- ViewModel/StateFlow repository layer النهائي.
- النسخة النهائية من navigation.
- التصدير والاستيراد عبر Android Storage Access Framework.
- PDF.
- OAuth.

## التحقق

لا توجد dependencies Gradle مثبتة داخل بيئة العمل الحالية، لذلك لم يتم الادعاء أن APK أو Room code تم تجميعه فعليًا هنا. تم فحص بنية الملفات ومطابقة إصدارات الأدوات مع التوثيق الرسمي الحالي.
