# ⚠️ Solución de Problemas - .EXE no abre

## 🔴 El .EXE no abre o cierra inmediatamente

### **Causa más probable: Archivos FXML no empaquetados en el JAR**

---

## ✅ SOLUCIÓN (Paso a Paso)

### Paso 1: Actualizar el pom.xml ✔️
He actualizado el archivo `pom.xml` para:
- Incluir explícitamente los recursos (FXML, XML, properties)
- Mejorar los transformers del Shade Plugin
- Manejar correctamente META-INF

**Cambios realizados:**
- ✅ Agregada sección `<resources>` en `<build>`
- ✅ Mejorados transformers en `maven-shade-plugin`

### Paso 2: Reconstruir el JAR
```bash
cd C:\Users\Alex\OneDrive\Documentos\SoftwareHorarios
mvn clean package
```

**⚠️ Si Maven no está en el PATH:**
1. Descarga Maven: https://maven.apache.org/download.cgi
2. Descomprime en `C:\Program Files\Apache\maven-3.9.x`
3. Agrega a Variables de Entorno:
   - Nueva variable: `M2_HOME` = `C:\Program Files\Apache\maven-3.9.x`
   - Agrega `%M2_HOME%\bin` al PATH

### Paso 3: Probar el JAR antes de generar EXE
```bash
# Ejecuta el JAR directamente para ver si funciona
java -jar target\horarios-db-app-1.0.0.jar
```

Si esto funciona ✅, el problema estaba en el empaquetado.

### Paso 4: Regenerar el EXE con Launch4j
1. **Abre Launch4j**
2. **Tab "Basic":**
   - Output file: `C:\Users\{TU_USUARIO}\Desktop\HorariosApp.exe`
   - Jar: `C:\Users\{TU_USUARIO}\OneDrive\Documentos\SoftwareHorarios\target\horarios-db-app-1.0.0.jar`

3. **Tab "JRE":**
   - Min JRE version: `21.0.0`
   - ☑ Marca: "Bundle a JRE with the executable"

4. **Click "Build wrapper"** ⚙️

---

## 🧪 Diagnóstico Avanzado

Si el JAR sigue sin funcionar, usa este script:

### Opción A: Script Debug (Windows)
```bash
cd C:\Users\Alex\OneDrive\Documentos\SoftwareHorarios
run-debug.bat
```

Esto ejecutará el JAR y te mostrará los errores exactos en la consola.

### Opción B: Desde PowerShell
```powershell
cd "C:\Users\Alex\OneDrive\Documentos\SoftwareHorarios"
java -jar target\horarios-db-app-1.0.0.jar
```

---

## 🚨 Errores Comunes y Soluciones

### ❌ "No se encontraron los recursos FXML"
**Síntoma:** Error en consola con `NullPointerException` en `App.java:18`

**Solución:** El pom.xml ya fue actualizado. Reconstruye:
```bash
mvn clean package
```

### ❌ "No se pudo crear la carpeta de datos"
**Síntoma:** Error mencionando `.horarios-escuela`

**Causa:** La aplicación no tiene permisos de escritura

**Solución:**
1. Ejecuta el .EXE como Administrador
2. O ejecuta desde una carpeta donde tengas permisos (no OneDrive)

### ❌ "Java 21 no encontrado"
**Solución:**
```powershell
java -version  # Verifica que esté instalado
```

Si no aparece, instala Java 21:
https://www.oracle.com/java/technologies/downloads/#java21

### ❌ "El Shade Plugin no incluye las dependencias"
**Solución:** Verifica que el JAR tenga al menos 50 MB:
```powershell
ls "C:\Users\Alex\OneDrive\Documentos\SoftwareHorarios\target\horarios-db-app-1.0.0.jar" | % { Write-Host "Tamaño: $($_.Length / 1MB) MB" }
```

Si tiene menos de 50 MB, el plugin no está funcionando bien.

---

## 📋 Checklist para Distribuir

- [ ] JAR se ejecuta localmente: `java -jar target/horarios-db-app-1.0.0.jar`
- [ ] JAR tiene al menos 50 MB
- [ ] EXE generado con Launch4j
- [ ] EXE incluye JRE (Java Runtime)
- [ ] Usuario puede ejecutar EXE sin Java instalado
- [ ] Base de datos se crea en `~/.horarios-escuela/horarios.db`

---

## 💡 Tips Finales

- **Para testing:** Usa `run-debug.bat` para ver logs en tiempo real
- **Para distribución:** El .EXE debe ser autónomo (incluye todo excepto SO)
- **Para actualizaciones:** Solo actualiza el .EXE, los datos persisten en `~/.horarios-escuela/`

---

## 📞 Si nada funciona:

1. Ejecuta el JAR directamente desde PowerShell (paso 3)
2. Comparte los **logs exactos** que aparecen
3. Verifica que `mvn clean package` termina con `BUILD SUCCESS`
