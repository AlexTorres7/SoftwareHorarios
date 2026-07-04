# 📚 SoftwareHorarios - Gestión de Horarios Académicos

Sistema de escritorio para la gestión integral de horarios escolares. Permite administrar maestros, materias, licenciaturas y asignaciones de forma sencilla, con exportación a Excel e interfaz intuitiva.

![Java](https://img.shields.io/badge/Java-21-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![Maven](https://img.shields.io/badge/Maven-3.8+-red)
![License](https://img.shields.io/badge/License-MIT-green)

---

## ✨ Características

- **Gestión de Maestros**: Registra y administra la información de los docentes
- **Gestión de Materias**: Crea y organiza las asignaturas disponibles
- **Gestión de Licenciaturas**: Administra las carreras o programas académicos
- **Asignación Flexible**: Asigna maestros a materias con disponibilidad horaria
- **Exportación a Excel**: Genera reportes en formato Excel de todos los horarios
- **Base de Datos Embebida**: SQLite integrado sin necesidad de servidor externo
- **Interfaz Gráfica**: Diseño intuitivo con JavaFX para facilidad de uso
- **Multiplataforma**: Ejecutable independiente para Windows, Linux y macOS

---

## 📋 Requisitos

- **Java 21** o superior
- **Maven 3.8** o superior
- **Windows/Linux/macOS**

### Verificar versiones instaladas:
```bash
java -version
mvn -version
```

---

## 🚀 Instalación y Ejecución

### 1️⃣ Clonar el repositorio
```bash
git clone https://github.com/tu-usuario/SoftwareHorarios.git
cd SoftwareHorarios
```

### 2️⃣ Compilar el proyecto
```bash
mvn clean compile
```

### 3️⃣ Ejecutar la aplicación
```bash
mvn javafx:run
```

---

## 📦 Empaquetar como JAR ejecutable

Para generar un archivo JAR con todas las dependencias incluidas:

```bash
mvn clean package
```

El resultado será: `target/horarios-db-app-1.0.0.jar`

### Ejecutar el JAR:
```bash
java -jar target/horarios-db-app-1.0.0.jar
```

---

## 🪟 Generar Ejecutable para Windows (.EXE)

### Opción 1: Usando Launch4j (recomendado)

1. **Descargar Launch4j**: [https://sourceforge.net/projects/launch4j/](https://sourceforge.net/projects/launch4j/)
2. **Descomprimir** en tu equipo
3. **Abrir Launch4j** y completar los siguientes campos:

   **Tab "Basic":**
   - Output file: `C:\Users\{tu-usuario}\Desktop\HorariosApp.exe`
   - Jar: `C:\ruta\a\tu\proyecto\target\horarios-db-app-1.0.0.jar`

   **Tab "JRE":**
   - Min JRE version: `21.0.0`
   - ☑ Marcar: "Bundle a JRE with the executable"

4. **Click en Build wrapper** ⚙️ (espera ~30 segundos)
5. **El archivo `.exe` estará listo en el Desktop**

---

## 📁 Estructura del Proyecto

```
SoftwareHorarios/
├── src/
│   ├── main/
│   │   ├── java/com/escuela/horarios/
│   │   │   ├── model/           # Entidades JPA (Maestro, Materia, etc.)
│   │   │   ├── repository/      # Acceso a datos
│   │   │   ├── service/         # Lógica de negocio (exportación, etc.)
│   │   │   ├── ui/
│   │   │   │   └── controller/  # Controladores JavaFX
│   │   │   └── persistence/     # Configuración JPA/Hibernate
│   │   └── resources/
│   │       ├── fxml/            # Layouts de la interfaz
│   │       └── persistence.xml  # Configuración de Hibernate
├── pom.xml                      # Configuración Maven
├── EMPAQUETADO.md              # Instrucciones de empaquetado
└── README.md                    # Este archivo
```

---

## 🗄️ Base de Datos

La aplicación utiliza **SQLite** como base de datos embebida. Los datos se guardan automáticamente en:

```
~/.horarios-escuela/horarios.db
```

No requiere configuración adicional ni servidor externo.

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|-----------|---------|----------|
| **Java** | 21 | Lenguaje de programación |
| **JavaFX** | 21.0.2 | Interfaz gráfica |
| **Hibernate ORM** | 6.5.2 | Mapeo objeto-relacional |
| **SQLite** | 3.45.3 | Base de datos embebida |
| **Apache POI** | 5.2.5 | Exportación a Excel |
| **Maven** | 3.8+ | Gestión de dependencias |

---

## 📊 Uso Principal

### Flujo básico:

1. **Crear Licenciaturas** (Carreras/Programas)
2. **Registrar Maestros** con disponibilidad horaria
3. **Crear Materias** a impartir
4. **Asignar Maestros a Materias** respetando disponibilidades
5. **Exportar a Excel** para visualizar el horario completo

---

## 🐛 Resolución de Problemas

### Problema: "Java 21 no encontrado"
**Solución**: Descarga e instala Java 21 desde [oracle.com](https://www.oracle.com/java/technologies/downloads/#java21)

### Problema: "Maven no encontrado"
**Solución**: Instala Maven desde [maven.apache.org](https://maven.apache.org/download.cgi) y agrega al PATH

### Problema: "Error al ejecutar `mvn javafx:run`"
**Solución**: Asegúrate de tener el pom.xml actualizado y ejecuta primero:
```bash
mvn clean install
```

---

## 🔧 Desarrollo

### Compilar sin ejecutar:
```bash
mvn clean compile
```

### Ejecutar pruebas de BD:
```bash
mvn exec:java -Dexec.mainClass="com.escuela.horarios.DbSmokeTest"
```

### Limpiar artifacts:
```bash
mvn clean
```

---

## 📝 Dependencias Principales

- **org.openjfx:javafx-controls** - Componentes UI
- **org.openjfx:javafx-fxml** - Carga de layouts XML
- **org.hibernate.orm:hibernate-core** - Persistencia
- **org.xerial:sqlite-jdbc** - Driver SQLite
- **org.apache.poi:poi-ooxml** - Exportación Excel
- **org.slf4j:slf4j-api** - Logging

Para ver la lista completa, consulta `pom.xml`

---

## 💡 Tips y Mejores Prácticas

- Haz backup de tu base de datos (`~/.horarios-escuela/horarios.db`) antes de actualizaciones importantes
- Usa la exportación a Excel como respaldo adicional de tus datos
- Para entornos de prueba, puedes regenerar la BD eliminando el archivo `.db`

---

## 📄 Licencia

Este proyecto está bajo la licencia **MIT**. Ver archivo [LICENSE](LICENSE) para más detalles.

---

## 👤 Autor

**Alex** - [kevvtorres24@gmail.com](mailto:kevvtorres24@gmail.com)

---

## 🤝 Contribuciones

Las contribuciones son bienvenidas. Para cambios mayores:

1. Fork del repositorio
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

---

## 📞 Soporte

Si encuentras problemas o tienes sugerencias, abre un [Issue](https://github.com/tu-usuario/SoftwareHorarios/issues).

---

**⭐ Si te fue útil, considera dar una estrella al repositorio**
