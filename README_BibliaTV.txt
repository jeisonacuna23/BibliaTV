======================================================
           MANUAL Y DOCUMENTACIÓN - BIBLIATV
======================================================

1. ESTRUCTURA DEL PROYECTO
El repositorio contiene dos aplicaciones independientes:
- App Android (Carpeta raiz / app / gradle)
- App Windows (Carpeta / windows)

------------------------------------------------------
2. APP ANDROID (Móvil / Tablet)
------------------------------------------------------
- Compilación: Automática vía GitHub Actions (build.yml)
- Se dispara cuando: Hay cambios en app/ o archivos de Android
- Firma: Usa secretos en GitHub (KEYSTORE_BASE64, etc.) para firmar el APK automáticamente.
- Funciones: Lectura de la biblia, búsqueda, interfaz adaptada para pantallas táctiles.

------------------------------------------------------
3. APP WINDOWS (PC / Laptop)
------------------------------------------------------
- Requisitos: Windows 7 SP1 en adelante (32 bits / x86), .NET Framework 4.8.
- Compilación: Automática vía GitHub Actions (windows.yml)
- Se dispara cuando: Hay cambios en windows/ o en el JSON de la biblia.
- Genera: Un archivo .exe en la carpeta bin/Release/.

FUNCIONES EXCLUSIVAS DE WINDOWS:
A. Interfaz Adaptativa:
   - Inicia maximizada manteniendo el marco de Windows.
   - Los capítulos aparecen como botones individuales al lado del nombre del libro (estilo Holyrics).
   - El botón del capítulo activo se pinta de azul.

B. Modo Proyección (Segunda Pantalla / HDMI):
   - Botón "Proyectar": Detecta automáticamente si hay una TV o proyector conectado.
   - Los controles "Anterior" y "Siguiente" (o las flechas del teclado) avanzan versículo por versículo.
   - La ventana de proyección es negra, sin bordes, a pantalla completa, con letra amarilla/blanca de alto contraste.

C. Búsqueda Inteligente:
   - Permite buscar palabras en toda la biblia.
   - Al hacer clic en un resultado de búsqueda, abre el capítulo correspondiente y proyecta automáticamente ese versículo.

------------------------------------------------------
4. FLUJO DE TRABAJO (GITHUB ACTIONS)
------------------------------------------------------
Los workflows están aislados para ahorrar tiempo:
- Si editas algo en /windows -> Solo compila el EXE de Windows.
- Si editas algo en /app -> Solo compila el APK de Android.
- Si editas ambos -> Compila los dos.

Para compilar manualmente:
Ve a la pestaña "Actions" en GitHub, selecciona el workflow (Build BibliaTV Windows o Build BibliaTV Release) y presiona "Run workflow".

------------------------------------------------------
5. CONFIGURACIÓN DE SECRETOS (GitHub)
------------------------------------------------------
Para que la firma del APK funcione, el repositorio requiere:
- KEYSTORE_BASE64: El archivo .jks convertido a base64.
- KEYSTORE_PASSWORD: Contraseña del almacén de claves.
- KEY_ALIAS: Alias de la llave.
- KEY_PASSWORD: Contraseña de la llave.
Estos se configuran en Settings > Secrets and variables > Actions.

======================================================
Generado automáticamente por el asistente de desarrollo.
======================================================
