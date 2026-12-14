# Guia Rápido: Enviar do Termux para o GitHub e Gerar o APK

1. Extraia o arquivo `nexus-mapper-android.zip` na memória do celular (ex.: `/sdcard/Download/nexus-mapper-android`).
2. No **Termux**, dê acesso ao armazenamento e entre na pasta:
   ```bash
   termux-setup-storage
   pkg update -y && pkg install -y git
   cp -r /sdcard/Download/nexus-mapper-android ~/nexus-mapper-android
   cd ~/nexus-mapper-android
   ```
3. Inicialize o Git e envie para o seu repositório no **GitHub**:
   ```bash
   git init
   git branch -M main
   git add .
   git commit -m "feat: Nexus Mapper com Menu Nexus Pro e Shizuku"
   git remote add origin https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git
   git push -u origin main
   ```
4. No GitHub, abra a aba **Actions**, aguarde o workflow **Build Nexus Mapper APK** terminar e baixe o artefato **NexusMapper-APK** (contendo o `.apk`).
