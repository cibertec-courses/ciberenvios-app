# CiberEnvíos

App Android de envío de paquetes para el curso de Pruebas de Software. La usamos como aplicación a probar con Appium y Serenity.

Los envíos y los pagos son ficticios. No hay backend: todo se guarda en una base SQLite dentro del teléfono.

<img src="capturas/inicio.png" width="240"> <img src="capturas/registro.png" width="240"> <img src="capturas/detalle.png" width="240">

## Cómo correrla

Se necesita JDK 21 y un emulador o celular con Android 8 en adelante. Desde Android Studio basta con abrir el proyecto y darle Run. Por consola:

```bash
./gradlew installDebug
```

El APK queda en `app/build/outputs/apk/debug/app-debug.apk`.

Para las capabilities:

```
appPackage   edu.pe.cibertec.ciberenvios
appActivity  edu.pe.cibertec.ciberenvios.ui.LoginActivity
```

## Usuarios y datos

Hay dos usuarios, los dos con la contraseña `Cibertec123`. `ana` ya tiene tres envíos y `nuevo` empieza sin ninguno.

| Código | Destinatario | Destino | Peso | Total | Estado |
|---|---|---|---|---|---|
| ENV-204518 | Maria Torres | Cusco | 3.5 kg | S/ 26.00 | En camino |
| ENV-201877 | Rosa Quispe | Iquitos | 5.2 kg | S/ 50.00 | Anulado |
| ENV-198342 | Luis Ramos | Arequipa | 2 kg | S/ 15.50 | Entregado |

En el login está la opción "Reiniciar datos de prueba", que deja la app con estos tres envíos. Las fechas se calculan a partir de ese día.

Un envío nuevo recibe un código al azar y se queda en Registrado hasta que alguien lo anule.

## Tarifas

| Destino | Primer kilo | Kilo adicional |
|---|---|---|
| Lima | S/ 8.00 | S/ 2.00 |
| Arequipa | S/ 12.00 | S/ 3.50 |
| Cusco | S/ 14.00 | S/ 4.00 |
| Iquitos | S/ 20.00 | S/ 6.00 |

La fracción cuenta como un kilo completo. El servicio exprés suma S/ 10.00 y la entrega a domicilio S/ 5.00. El cupón `ENVIO10` descuenta 10% del total.

Por ejemplo, 3.5 kg a Arequipa por exprés y a domicilio sale S/ 37.50. Con el cupón baja a S/ 33.75.

## Mensajes de error

| Caso | Mensaje |
|---|---|
| Login sin usuario | El usuario es obligatorio |
| Login sin contraseña | La contraseña es obligatoria |
| Usuario o contraseña incorrectos | Credenciales inválidas |
| Rastrear sin código | Ingresa el código del envío |
| Rastrear un código que no existe o es de otro usuario | Envío no encontrado |
| Peso vacío o cero | El peso debe ser mayor a cero |
| Peso mayor a 30 | El peso máximo es 30 kg |
| Sin destinatario | El destinatario es obligatorio |
| DNI incompleto | El DNI debe tener 8 dígitos |
| Celular incorrecto | El celular debe tener 9 dígitos y empezar con 9 |
| A domicilio sin dirección | La dirección es obligatoria |
| Cupón incorrecto | Cupón no válido |
| Pagar sin elegir método | Elige un método de pago |
| Anular un envío en camino o entregado | Solo se puede anular un envío registrado |
| Anular un envío anulado | El envío ya está anulado |

## Ids

| Pantalla | Ids |
|---|---|
| Login | `inp_usuario` `inp_clave` `btn_ingresar` `btn_reiniciar_datos` `lbl_datos_reiniciados` `err_usuario` `err_clave` `err_login` |
| Barra inferior | `nav_inicio` `nav_envios` `nav_agencias` `nav_perfil` |
| Inicio | `lbl_bienvenida` `inp_codigo` `btn_rastrear` `err_rastreo` `btn_enviar` `btn_cotizar` `btn_ver_todos` `lbl_sin_envios` |
| Envío en curso | `tarjeta_activo` `lbl_activo_destino` `lbl_activo_detalle` `lbl_activo_estado` `lbl_activo_llegada` |
| Envíos | `inp_buscar` `chip_todos` `chip_registrado` `chip_en_camino` `chip_entregado` `chip_anulado` `lst_envios` `lbl_sin_envios` |
| Cada envío de la lista | `item_envio` `lbl_item_destinatario` `lbl_item_codigo` `lbl_item_destino` `lbl_item_estado` |
| Cotizar | `spn_destino` `inp_peso` `err_peso` `btn_cotizar` `lbl_ruta` `opc_estandar` `opc_expres` `btn_continuar` |
| Registrar, paso 1 | `lbl_paso` `spn_destino` `inp_peso` `err_peso` `opc_estandar` `opc_expres` `btn_continuar` |
| Registrar, paso 2 | `inp_destinatario` `inp_dni` `inp_celular` `opc_agencia` `opc_domicilio` `inp_direccion` `err_destinatario` `err_dni` `err_celular` `err_direccion` |
| Registrar, paso 3 | `lbl_resumen_tarifa` `lbl_resumen_servicio` `lbl_resumen_entrega` `lbl_resumen_descuento` `lbl_resumen_total` `inp_cupon` `btn_aplicar` `lbl_cupon_aplicado` `err_cupon` `opc_yape` `opc_tarjeta` `opc_efectivo` `err_pago` |
| Constancia | `lbl_envio_registrado` `img_qr` `lbl_codigo` `lbl_destinatario` `lbl_destino` `lbl_llegada` `lbl_monto` `btn_ver_envio` `btn_ir_inicio` |
| Detalle | `lbl_estado` `lbl_llegada` `lbl_codigo` `lbl_ubicacion` `lbl_destinatario` `lbl_dni` `lbl_celular` `lbl_destino` `lbl_entrega` `lbl_peso` `lbl_servicio` `lbl_pago` `lbl_monto` `btn_anular` `err_anular` `bloque_mapa` |
| Historial del detalle | `item_hito` `lbl_hito_estado` `lbl_hito_lugar` `lbl_hito_fecha` |
| Agencias | `chip_lima` `chip_arequipa` `chip_cusco` `chip_iquitos` `bloque_mapa` `item_agencia` `lbl_agencia_nombre` `lbl_agencia_direccion` `lbl_agencia_horario` |
| Perfil | `lbl_perfil_nombre` `lbl_perfil_usuario` `lbl_perfil_correo` `lbl_perfil_celular` `swt_notificaciones` `btn_cerrar_sesion` |

`spn_destino` abre la lista de ciudades. Cada ciudad tiene el id `lbl_spinner_opcion`, y la elegida se lee en `lbl_spinner_seleccion`.

Dentro de cada `opc_` están `lbl_opcion_titulo`, `lbl_opcion_detalle` y `lbl_opcion_precio`. La opción marcada tiene `selected=true`.

En los diálogos, Aceptar es `android:id/button1` y Cancelar `android:id/button2`.

El mapa es un WebView con Leaflet y OpenStreetMap, así que necesita internet. Lo demás funciona sin conexión.

Para comprobar que el mapa está en pantalla se usa `bloque_mapa`. Para leer lo que tiene adentro hay que pasar al contexto `WEBVIEW_edu.pe.cibertec.ciberenvios`, y Appium necesita un chromedriver de la misma versión que el WebView del teléfono.

## Licencias

En la carpeta `licencias` están las de Leaflet, la fuente Figtree y los íconos de Lucide.
