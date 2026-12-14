# Proyecto Integrador — Minimarket Davidvelz

Aplicativo de escritorio (Java Swing) con arquitectura **MVC** y MySQL. Incluye login con
roles configurables, **una sola ventana** con `JPanel`, CRUDS, carrito con IVA 16 %, control
de stock transaccional, módulo de boleta y administración de usuarios/permisos.

**Creador:** davidvels (edavidvcz)

---

## 1. Requisitos

- JDK 17 o superior.
- MySQL 8 / MariaDB 10+ en `localhost:3306`.
- IntelliJ IDEA o terminal con `javac`/`java`.
- Driver JDBC en `pom.xml` (`com.mysql:mysql-connector-j:9.3.0`) y en
  `lib/mysql-connector-j-9.3.0.jar` para ejecutar sin Maven.

## 2. Base de datos

```bash
# 1) Si el usuario de la aplicación aún no existe, ejecutar como root:
mysql -u root -p < sql/02_crear_usuario.sql

# 2) Como usuario con permisos de creación (root o davidvelz si ya tiene GRANT):
mysql -u root -p < sql/01_crear_base_datos.sql

# Si la BD ya existía de una versión anterior:
mysql -u davidvelz -p < sql/03_actualizar_roles_permisos.sql

# Si la BD viene de una versión que aún usaba RFC (requiere ALTER TABLE):
mysql -u root -p < sql/04_renombrar_rfc_a_ruc_dni.sql
```

Los scripts crean `tienda_db`, el usuario de la aplicación (`davidvelz`), las tablas y los
datos iniciales. Se pueden ejecutar varias veces sin duplicar registros. Si en MySQL aparece
`Access denied for user 'davidvelz'@'localhost' (error 1045)`, ejecute primero el paso 1.

| Dato | Valor |
|---|---|
| Base de datos | `tienda_db` |
| Usuario MySQL | `davidvelz` |
| Contraseña | `hellmepo` |
| URL JDBC | `jdbc:mysql://localhost:3306/tienda_db` |

Las credenciales están solo en `src/main/resources/db.properties`.

### Usuarios iniciales (claves guardadas como SHA-256)

| Usuario | Contraseña | Rol | Accesos por defecto en BD |
|---|---|---|---|
| `admin` | `admin123` | ADMIN | Inicio, Ventas, Clientes, Categorías, Productos, Boleta, Usuarios |
| `cajero` | `cajero123` | CAJERO | Inicio, Ventas, Clientes |

## 3. Permisos configurados en MySQL

Los accesos **no** están escritos en el código: se leen de tres tablas.

```
rol            → roles activos (ADMIN, CAJERO)
modulo         → catálogo: INICIO, VENTAS, CLIENTES, CATEGORIAS, PRODUCTOS, BOLETA, USUARIOS
rol_modulo     → relación rol ↔ módulo permitido
```

- `Seguridad.recargar()` lee esas tablas en cada inicio de sesión.
- `FrmPrincipal` construye el menú lateral y `PanelInicio` construye los accesos rápidos
  únicamente con los módulos que la BD autoriza para el rol.
- `Seguridad.verificar(...)` impide abrir un panel aunque se llame al método desde otro sitio.
- El administrador puede cambiar los permisos en la pestaña **Permisos por rol** de
  **Usuarios**; los cambios se graban en `rol_modulo` y el menú se redibuja al instante.
- También se pueden editar con SQL:

```sql
-- Quitar Boleta al cajero
DELETE FROM rol_modulo WHERE rol_nombre='CAJERO' AND modulo_codigo='BOLETA';
-- Dársela de nuevo
INSERT INTO rol_modulo (rol_nombre, modulo_codigo) VALUES ('CAJERO','BOLETA');
```

Para agregar otro perfil, inserte el rol y sus módulos; `rol_modulo` no permite
duplicados y solo acepta roles y módulos existentes (FK).

## 4. Una sola ventana

`FrmPrincipal` es el único `JFrame`. Usa un `CardLayout` sobre un `JPanel` central:

```
┌─────────────┬──────────────────────────────────────────┐
│ Inicio      │  Panel activo (JPanel)                    │
│ Ventas      │  Login / Inicio / Ventas / Clientes /     │
│ Clientes    │  Categorías / Productos / Boleta / Usuarios│
│ ...         │                                          │
│ Cerrar ses. │                                          │
└─────────────┴──────────────────────────────────────────┘
```

No hay `JDialog` ni ventanas secundarias. Cada módulo implementa `PanelModulo.alMostrar()`,
que recarga sus datos cada vez que se hace visible. El botón "Volver al inicio" cambia de
panel; en Ventas el carrito se conserva hasta confirmar o limpiar.

La pantalla inicial tras el login (`PanelInicio`) muestra un resumen del perfil y una
cuadrícula de botones con solo las acciones autorizadas para ese rol.

### Venta sin memorizar códigos

En **Ventas**, debajo del campo **Código o Nombre** hay una etiqueta discreta que
solo se enciende cuando lo escrito identifica un producto sin ambigüedad:

- `P001` → `→ P001 - Arroz 1 kg`
- `arroz` → `→ P001 - Arroz 1 kg`
- `P00` (muchas coincidencias) → la etiqueta permanece en blanco.

Así el cajero confirma **código y nombre** antes de pulsar Enter, sin desplegar un catálogo de
mil productos. El lector de código sigue funcionando: el código exacto siempre gana.

El campo **Cantidad** (por defecto 1) se aplica al agregar y al pulsar **Cambiar cantidad**
(si solo hay un renglón, basta con escribir la cantidad). Si supera el stock disponible —
descontando lo que ya está en el carrito— se avisa y no se agrega; si hay stock suficiente no
se muestra ningún mensaje.

### Código de producto autogenerado

En **Productos → Nuevo**, el campo **Código:** ya viene lleno con el siguiente disponible
(`P001`, `P002`, …) y una pista italizada indica el valor asignado. No hace falta escribirlo:
si se borra, `ProductoController.guardar()` lo genera desde la BD al guardar. Si el negocio
usa códigos propios o un lector, se puede escribir otro y se respeta siempre que sea único.

### Cliente en la venta

El campo **Cliente (ID o nombre)** es editable y arranca con `Público en general`. Al escribir,
la lista desplegable se filtra en memoria por **ID, nombre o RUC/DNI** (sin consultar MySQL en cada
tecla, para que funcione bien con más de 1000 clientes). La lista muestra `ID - Nombre` y basta
con elegir una opción. También se acepta directamente el **ID exacto** o el **nombre exacto**;
si la búsqueda es ambigua, se pide seleccionar de la lista para no imputar la venta al cliente
equivocado. El alta de clientes solo exige el nombre: RUC/DNI, teléfono y correo son opcionales.

### Boleta guardada en archivo

En **Boleta**, el botón **Guardar boleta (.txt)** escribe la vista previa en
`boletas/<numero>.txt` (por ejemplo `boletas/B00000001.txt`) con codificación UTF-8.
La carpeta se crea automáticamente y el mensaje indicará la ruta completa. No requiere
impresora ni configuración adicional.

### Administración de usuarios (solo ADMIN)

Pestaña **Usuarios**: alta de cajeros o administradores, modificación de nombre/rol/estado,
baja y reactivación lógicas, desbloqueo y cambio de contraseña (hash SHA-256).
El sistema impide desactivar el propio usuario y dejar sin administradores activos.

Cada usuario tiene un **turno** que define cuándo puede iniciar sesión:

- **Mañana**: 07:00–13:00.
- **Tarde**: 13:00–21:00.
- **Personalizado**: hora de ingreso y salida definidas por el administrador, útil para reemplazos.
- **Sin turno**: sin restricción de horario.

El sistema permite ingresar **10 minutos antes** del turno y permanecer hasta **20 minutos después** para cerrar caja. Fuera de esa ventana rechaza el ingreso y muestra el horario al usuario.
El turno se ve en la tabla de usuarios y en el panel lateral de la sesión.

Pestaña **Permisos por rol**: casillas por módulo para cada rol de la BD.

## 5. Ejecutar

### IntelliJ IDEA
1. `File → Open` sobre esta carpeta.
2. Ejecutar `pe.davidvelz.mmarket.Main`.

> `ConexionBD` busca `db.properties` en el classpath y, si el IDE no lo copia a
> `out/production/...`, lo busca en `src/main/resources/`. Lo mismo hace con el driver
> en `lib/`. Si sale error **1045**, ejecute el script SQL con el usuario correcto.

### Terminal (sin Maven)

```bash
bash scripts/compilar.sh
bash scripts/ejecutar.sh
java -cp "out/production/proyecto final:lib/*" pe.davidvelz.mmarket.PruebaConexion
```

## 6. Estructura MVC

```
src/main/java/pe/davidvelz/mmarket/
├── Main.java                  Punto de entrada (abre FrmPrincipal)
├── PruebaConexion.java        Prueba de JDBC
├── config/ConexionBD.java     Única puerta a MySQL (db.properties + driver)
├── model/                     Usuario, Rol, Modulo, Categoria, Producto, Cliente,
│                              Carrito, ItemCarrito, Venta, DetalleVenta, Boleta, ...
├── dao/                       UsuarioDAO, PermisoDAO, CategoriaDAO, ProductoDAO,
│                              ClienteDAO, VentaDAO, BoletaDAO (todo el SQL)
├── controlador/               Seguridad (permisos desde BD), LoginController,
│                              UsuarioController, CategoriaController,
│                              ProductoController, ClienteController,
│                              VentaController, BoletaController
└── vista/                     FrmPrincipal (JFrame único), PanelLogin, PanelInicio,
                               PanelVenta, PanelCliente, PanelCategoria,
                               PanelProducto, PanelBoleta, PanelUsuario,
                               Navegador, PanelModulo, UiUtil
```

La vista nunca escribe SQL; el DAO nunca abre ventanas; el controlador valida y decide.
Los paneles piden al `Navegador` que cambie de `JPanel`, nunca crean ventanas.

## 7. Cobertura de requerimientos

| Requerimiento | Implementación |
|---|---|
| Login contra BD, 3 fallos bloquean | `UsuarioDAO.verificar()`: transacción con `intentos_fallidos` y `bloqueado`; `PanelLogin` cuenta usuarios inexistentes |
| Roles y accesos desde BD | `rol`, `modulo`, `rol_modulo` + `Seguridad` + editor en `PanelUsuario` |
| Vista predeterminada por rol | `PanelInicio`: acciones rápidas según permisos del rol |
| Administrar usuarios | `PanelUsuario` + `UsuarioController` + `UsuarioDAO` (alta, edición, baja lógica, clave, desbloqueo) |
| Una sola ventana con JPANEL | `FrmPrincipal` + `CardLayout`; sin `JDialog` para ventas ni clientes |
| CRUD categorías + baja lógica | `PanelCategoria` / `CategoriaController` / `CategoriaDAO` → columna `activo` |
| CRUD productos | Código UNIQUE, `precio > 0`, `stock >= 0`, búsqueda por nombre o código |
| Código autogenerado | Al crear un producto se sugiere `P001`, `P002`, …; si se deja vacío se genera al guardar; se puede escribir otro código |
| Alerta de stock bajo | En la lista de Productos, valores menores a 5 se muestran en rojo, negrita y con `⚠` (con tooltip explicativo) |
| CRUD clientes | Solo el nombre es obligatorio; RUC/DNI, teléfono y correo opcionales; `Público en general` (id 1) protegido de baja |
| Registro de venta | `PanelVenta`: carrito por código/nombre, cambiar cantidad, quitar renglón, subtotal, IVA 16 % y total con `BigDecimal` |
| Cliente en la venta | Campo editable con `Público en general` por defecto; al escribir se filtran coincidencias por **ID, nombre o RUC/DNI** (ideal con más de 1000 clientes); se acepta ID exacto, nombre exacto o selección de la lista |
| Venta sin memorizar códigos | Etiqueta de ayuda bajo el campo: solo muestra código + nombre si la coincidencia es única; con varias no muestra nada; escaneo exacto conservado |
| Control de inventario | `VentaDAO.registrar()`: `UPDATE ... WHERE stock >= ?` en una sola transacción; rollback si falta stock |
| Control de sesiones | Temporizador en `FrmPrincipal`: cierra sesión por inactividad o tiempo total; muestra tiempo restante en el panel lateral |
| Tiempos de sesión por usuario | Columnas `tiempo_limite_inactividad` y `tiempo_total_sesion` en `usuario` (default **10 min**); editables desde `PanelUsuario` |
| Configuración general de tiempos | Tabla `configuracion`: valores por defecto para nuevos usuarios; aplicación masiva a todos los usuarios existentes desde `PanelUsuario → Configuración de sesiones` |
| Turnos por usuario | Columnas `turno`, `turno_inicio` y `turno_fin` en `usuario`: Mañana 07:00–13:00, Tarde 13:00–21:00, Personalizado y Sin turno desde `PanelUsuario` |
| Ventana de acceso por turno | Permite ingresar 10 minutos antes del turno y hasta 20 minutos después para cerrar caja; fuera de esa ventana se bloquea el ingreso |
| Cierre de caja | Módulo `Cierre de caja`: cada usuario registra su cierre y ve ventas/cantidad/total desde el último cierre |
| Informe de ventas por vendedor | El administrador filtra por vendedor y fechas para ver cierres y total generado en el periodo |
| Boleta | `PanelBoleta` + `BoletaController` + `BoletaDAO`: consulta, últimas boletas, detalle, vista previa y guardado en `boletas/B00000001.txt` |

### Cierre de caja e informe de ventas

- En el módulo **Cierre de caja** cada usuario puede presionar **Cerrar caja** al final de su turno o cuando lo necesite.
- El cierre registra cuántas ventas hizo y el total generado desde su último cierre.
- El administrador puede abrir la pestaña **Informe por vendedor**, elegir un vendedor y un rango de fechas, y ver el total generado y los cierres registrados.
- Los datos se guardan en la tabla `cierre_caja`.

### Control de sesiones (tiempos de inactividad y duración)

El sistema puede cerrar automáticamente la sesión de un usuario por dos motivos:

1. **Inactividad**: si el usuario no presiona ninguna tecla ni hace clic durante los minutos configurados en `tiempo_limite_inactividad`.
2. **Tiempo total de sesión**: si pasan los minutos configurados en `tiempo_total_sesion` desde que inició sesión.

Ambos valores se guardan en la tabla `usuario`. El valor predeterminado es **10 minutos** para cada uno.

#### Configuración desde la aplicación

En el módulo **Usuarios** hay tres pestañas:

1. **Usuarios**: alta, edición y baja de usuarios. Cada usuario tiene sus propios campos:
   - **Límite inactividad (min)**: minutos sin actividad antes de cerrar la sesión. Predeterminado: **10**.
   - **Tiempo sesión (min)**: minutos totales de sesión antes de obligar a iniciar sesión de nuevo. Predeterminado: **10**.
   - **Turno**: Mañana, Tarde, Personalizado (con hora de ingreso y salida) o Sin turno.

2. **Permisos por rol**: asigna módulos a cada rol (ADMIN, CAJERO).

3. **Configuración de sesiones**: permite al administrador establecer los **valores por defecto del sistema** que se aplican a los usuarios nuevos, y aplicarlos masivamente a todos los usuarios existentes:
   - **Límite inactividad por defecto (min)**
   - **Tiempo sesión por defecto (min)**

#### Pantalla de sesión

Mientras hay una sesión activa, el panel lateral muestra:

```
Tiempo restante:
Inactividad: 5 min
Sesión: 45 min
```

El nombre, el rol y el turno del usuario aparecen sobre el tiempo restante. Si el usuario no interactúa, un temporizador revisa cada minuto si se excedió algún límite. Al expirar, el sistema cierra la sesión automáticamente, muestra un aviso y vuelve al login.

#### Migración

Para bases de datos existentes, ejecutar los scripts en orden:

```bash
mysql -u root -p < sql/05_tiempos_sesion.sql
mysql -u root -p < sql/06_configuracion_sesion.sql
mysql -u davidvelz -p < sql/08_turnos.sql
mysql -u davidvelz -p < sql/09_cierre_caja.sql
```

### Reglas de cálculo

```
subtotal = Σ(precio_unitario × cantidad)      // precios sin impuesto
IVA      = subtotal × 0.16
total    = subtotal + IVA
```

Todo monto usa `BigDecimal` y `DECIMAL(10,2)` (nunca `double`).

## 8. Pruebas sugeridas

1. Ingresar con `cajero / cajero123`: el menú y el inicio solo muestran Inicio, Ventas y Clientes.
2. Ingresar con `admin / admin123`: aparecen además Categorías, Productos, Boleta y Usuarios.
3. En **Usuarios → Permisos por rol**, quitar Clientes al cajero, guardar y comprobar que su menú ya no lo muestra tras volver a iniciar sesión.
4. Crear un cajero desde **Usuarios**, cambiarle la clave y desbloquearlo si se bloquea por 3 fallos.
5. Equivocar la clave 3 veces con `admin` y desbloquearlo desde otra sesión de administrador.
6. Hacer una venta con 3 productos en el mismo panel, cambiar cantidades y confirmar: revisar stock y boleta.
7. Intentar vender más unidades de las existentes: aparece "Stock insuficiente" y no se crea la venta.
8. En **Usuarios → Configuración de sesiones**, cambiar los valores por defecto (ej. inactividad 20 min, sesión 120 min), guardar y crear un usuario nuevo: ver que trae esos valores por defecto.
9. Desde la misma pestaña, hacer clic en **Aplicar a todos los usuarios** y verificar que todos los usuarios existentes reciben los nuevos tiempos.
