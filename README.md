# APK Analyzer — Website (GitHub Pages)

Yeh ek single HTML file hai jo poori tarah **browser ke andar** chalti hai —
koi server, koi backend, koi build-step nahi chahiye.

## GitHub Pages par live karna (bina kisi command ke)

1. GitHub par ek naya repository banayein (jaise `apk-analyzer`).
2. Us repo mein **"Add file" → "Upload files"** se is `index.html` file ko
   upload karein. **Naam bilkul `index.html` hi rakhein** — yeh zaroori hai,
   GitHub Pages isi naam ki file ko home page banata hai.
3. **Commit changes** dabayein.
4. Repo ke **Settings** tab mein jaayein → bayi taraf **Pages** par tap karein.
5. **"Build and deployment" → Source** mein **"Deploy from a branch"**
   चुनें, Branch mein **`main`** aur folder **`/ (root)`** select karke
   **Save** dabayein.
6. 1-2 minute wait karein. Upar hi ek link dikhega jaisa:
   `https://<aapka-username>.github.io/apk-analyzer/`
   — yehi aapki live website hai.

## Yeh kya karta hai

- APK file (.apk) chunne dete hai — file kahin upload nahi hoti, sab kuch
  aapke phone/browser ke andar hi process hota hai.
- APK ko ek zip ki tarah khol kar (JSZip library) andar se sari readable
  strings nikalta hai.
- Inme se class names, permissions aur keyword-matched cheezein
  (Login, Dashboard, Root Detection, SSL Pinning, waghera) alag kar ke
  dikhata hai.

## Limitation (zaroor padhein)

- Yeh poora Java source code **reconstruct nahi karta** — sirf raw strings
  aur class-names nikalta hai aur unhe tag karta hai. Full decompiled code
  ke liye desktop tool (jaise JADX) hi chahiye.
- Obfuscated apps (ProGuard/R8) mein class names bemani ho jate hain
  (`a.b.c` jaisi), isliye keyword-matching kaam nahi karegi.
- "Launcher activity" aur "package name" sirf **best-guess (anumaan)** hain,
  guaranteed sahi nahi.
- Sirf apni khud ki ya permission wali APK par istemal karein.
