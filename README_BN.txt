PC Screen Marker – Android project

এই সংস্করণে:
- PC-এর মতো ভাসমান দুই-সারি টুলবার
- Pen, Pencil, Line, Arrow, Rectangle, Circle
- Pointer mode
- Red, Green, Blue colour selection
- Eraser, Undo, Clear
- Toolbar-এর MOVE title ধরে টেনে সরানো যায়
- Screen Recorder নেই

ইনস্টল:
1) GitHub-এ একটি নতুন repository তৈরি করুন।
2) এই ZIP extract করে সব ফাইল repository-তে upload করুন।
3) Actions tab খুলুন এবং Build Android APK workflow চালান।
4) workflow শেষ হলে Artifacts থেকে PC-Screen-Marker-APK ডাউনলোড করুন।
5) APK ফোনে ইনস্টল করুন। Android-এ 'Install unknown apps' অনুমতি লাগতে পারে।
6) অ্যাপ খুলে overlay permission দিন, তারপর Start floating marker চাপুন।

সীমাবদ্ধতা:
- Android-এর overlay permission প্রয়োজন।
- আঁকার স্তরটি স্ক্রিনের টাচ গ্রহণ করে; আঁকার সময় নিচের অ্যাপের বাটনে ট্যাপ করা যাবে না।
- Pointer একটি draggable visual cursor; এটি প্রকৃত hardware mouse input emulation নয়।
- Text tool এবং screenshot capture এই build-এ নেই।
- Screen recording ইচ্ছাকৃতভাবে নেই।
