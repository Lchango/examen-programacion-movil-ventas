# 📝 ENUNCIADO DEL EXAMEN - Programación Móvil (4to Semestre)

## Examen Práctico: App de Ventas de Libros con Firebase Firestore

**Duración:** 60 minutos
**Puntaje:** 5.00 puntos
**Modalidad:** Individual
**IDE:** Android Studio

---

## 🎯 Objetivo

Completar una aplicación Android de una sola pantalla que permita:
1. **Registrar ventas** de libros (nombre, cantidad, precio unitario)
2. **Guardar automáticamente** en Firebase Firestore
3. **Listar todas las ventas** registradas en un RecyclerView

---

## 📋 Instrucciones Paso a Paso

Tu examen contiene **9 TODO marcados** en el código. Debes completarlos **en orden exacto** para que la aplicación funcione correctamente.

### ⚠️ IMPORTANTE: Lee cada TODO completamente antes de implementar

---

## 🔧 TODO 1-3: Modelo de Datos (Venta.java)

### **TODO 1 - Calcular Total (línea 26-28)**

**Archivo:** `app/src/main/java/com/teclemas/examensegundoparcial/models/Venta.java`

**Ubicación:** Constructor `Venta(String libro, int cantidad, double precioUnitario)`

**Tarea:**
Calcula el total de la venta multiplicando cantidad por precio unitario.

```java
// TODO 1: Calcula el total
total = cantidad * precioUnitario;
```

**Ejemplo:**
- Libro: "Clean Code"
- Cantidad: 2
- Precio unitario: $49.99
- **Total esperado: $99.98**

---

### **TODO 2 - Asignar Fecha Actual (línea 31-33)**

**Ubicación:** Mismo constructor, después de TODO 1

**Tarea:**
Asigna la fecha y hora actual a la variable `fechaRegistro` usando `Timestamp.now()`.

```java
// TODO 2: Asigna la fecha/hora actual
fechaRegistro = Timestamp.now();
```

**Por qué es importante:**
- Firestore necesita saber cuándo se registró cada venta
- `Timestamp.now()` obtiene la fecha/hora del servidor de Firebase

---

### **TODO 3 - Mapear Campos para Firestore (línea 39-51)**

**Ubicación:** Método `toMap()` de la clase Venta

**Tarea:**
Mapea todos los campos de la venta a un diccionario que Firestore entienda. Copia estos pares clave-valor:

```java
// TODO 3: Mapea todos los campos
data.put("libro", libro);
data.put("cantidad", cantidad);
data.put("precioUnitario", precioUnitario);
data.put("total", total);
data.put("fechaRegistro", fechaRegistro);
```

**Por qué es importante:**
- Firestore almacena documentos con campos específicos
- Si no mapeas correctamente, los datos no se guardarán
- Los nombres ("libro", "cantidad", etc.) DEBEN ser exactos

---

## 🎨 TODO 4: Adapter (VentaAdapter.java)

### **TODO 4 - Mostrar Datos en Pantalla (línea 35-47)**

**Archivo:** `app/src/main/java/com/teclemas/examensegundoparcial/ui/adapters/VentaAdapter.java`

**Ubicación:** Método `onBindViewHolder` de la clase `VentaAdapter`

**Tarea:**
Rellena los 3 TextViews con los datos de la venta:

```java
// TODO 4: Mostrar datos en los 3 TextView
holder.tvLibro.setText(venta.getLibro());

String detailText = String.format("Cantidad: %d | Precio: $%.2f",
        venta.getCantidad(),
        venta.getPrecioUnitario());
holder.tvDetalle.setText(detailText);

String totalText = String.format("Total: $%.2f", venta.getTotal());
holder.tvTotal.setText(totalText);
```

**Ejemplo de resultado en pantalla:**
```
Clean Code
Cantidad: 2 | Precio: $49.99
Total: $99.98
```

**Detalles importantes:**
- `%d` = número entero (cantidad)
- `%.2f` = decimal con 2 posiciones (precios)
- Usa `String.format()` para formatear correctamente

---

## 🔐 TODO 5-7: Validaciones y Lógica (MainActivity.java)

### **TODO 5 - Validar y Convertir con Seguridad (línea 83-87)**

**Archivo:** `app/src/main/java/com/teclemas/examensegundoparcial/ui/activities/MainActivity.java`

**Ubicación:** Método `leerFormulario()`

**Tarea:**
Protege el código contra excepciones de conversión numérica usando try-catch:

```java
// TODO 5: Validar campos y conversión numerica segura
try {
    int cantidad = Integer.parseInt(cantidadTxt);
    double precio = Double.parseDouble(precioTxt);

    if (TextUtils.isEmpty(libro) || cantidad <= 0 || precio <= 0) {
        return null;  // Datos inválidos
    }

    // Resto del código...
    double total = calcularTotal(cantidad, precio);
    Venta venta = new Venta();
    venta.setLibro(libro);
    venta.setCantidad(cantidad);
    venta.setPrecioUnitario(precio);
    venta.setTotal(total);
    venta.setFechaRegistro(Timestamp.now());
    return venta;

} catch (NumberFormatException e) {
    return null;  // El usuario ingresó letras
}
```

**Por qué es importante:**
- Si el usuario ingresa "abc" en Cantidad, `Integer.parseInt()` lanza excepción
- Sin try-catch, la app se bloquea ("se crashea")
- Con try-catch, la app maneja el error gracefully

---

### **TODO 6 - Completar Validaciones (línea 104-113)**

**Ubicación:** Método `validarCampos()`

**Tarea:**
Este método **YA tiene el código implementado**, pero debes verificar que esté correcto:

```java
// TODO 6: Reforzar validaciones
return  !TextUtils.isEmpty(libro)              // Libro no vacío
        && !TextUtils.isEmpty(cantidadTxt)    // Cantidad no vacío
        && !TextUtils.isEmpty(precioTxt)      // Precio no vacío
        && Integer.valueOf(cantidadTxt) > 0   // Cantidad > 0
        && Double.valueOf(precioTxt) > 0;     // Precio > 0
```

**Validaciones que verifica:**
1. ✓ Campo libro no está vacío
2. ✓ Campo cantidad no está vacío Y es mayor que 0
3. ✓ Campo precio no está vacío Y es mayor que 0

---

### **TODO 7 - Calcular Total (línea 117-119)**

**Ubicación:** Método `calcularTotal()`

**Tarea:**
Implementa la fórmula para calcular el total:

```java
// TODO 7: Implementar cálculo de total
return cantidad * precioUnitario;
```

**Sencillo:** Una sola línea de código.

---

## 💾 TODO 8-9: Firestore (MainActivity.java)

### **TODO 8 - Guardar en Firestore (línea 123-134)**

**Ubicación:** Método `guardarVentaFirestore()`

**Tarea:**
Guarda la venta en la colección "ventas" de Firestore:

```java
// TODO 8: Guardar en coleccion "ventas"
Map<String, Object> data = venta.toMap();
db.collection("ventas").add(data)
        .addOnSuccessListener(documentReference -> {
            Toast.makeText(this, "Venta registrada", Toast.LENGTH_SHORT).show();
            limpiarFormulario();
            cargarVentasFirestore();
        })
        .addOnFailureListener(e ->
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show());
```

**Qué hace cada parte:**
1. `venta.toMap()` → Convierte la venta a diccionario (TODO 3)
2. `db.collection("ventas").add(data)` → Agrega a Firestore
3. `addOnSuccessListener` → Si se guardó exitosamente:
   - Muestra mensaje "Venta registrada"
   - Limpia el formulario
   - Recarga la lista
4. `addOnFailureListener` → Si hay error:
   - Muestra mensaje "Error al guardar"

**Importante:**
- Después de guardar SIEMPRE debes recargar la lista con `cargarVentasFirestore()`
- Así el usuario verá su venta en pantalla inmediatamente

---

### **TODO 9 - Cargar Ventas desde Firestore (línea 138-150)**

**Ubicación:** Método `cargarVentasFirestore()`

**Tarea:**
Consulta y carga todas las ventas desde Firestore:

```java
// TODO 9: Consultar "ventas", convertir y actualizar lista
Task<QuerySnapshot> task = db.collection("ventas").get();
task.addOnSuccessListener(queryDocumentSnapshots -> {
    ventas.clear();  // Limpia la lista anterior

    // Por cada documento en la colección:
    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
        Map<String, Object> map = document.getData();
        ventas.add(Venta.fromMap(document.getId(), map));
    }

    // Notifica al adapter que los datos cambiaron
    ventaAdapter.notifyDataSetChanged();

}).addOnFailureListener(e ->
        Toast.makeText(this, "Error al cargar ventas", Toast.LENGTH_SHORT).show());
```

**Qué hace cada parte:**
1. `db.collection("ventas").get()` → Obtiene todos los documentos
2. `ventas.clear()` → Limpia la lista (evita duplicados)
3. Loop `for` → Itera cada documento
4. `Venta.fromMap()` → Convierte el diccionario a objeto Venta
5. `ventaAdapter.notifyDataSetChanged()` → **IMPORTANTE** - Le dice al RecyclerView que actualice la pantalla

**⚠️ ERROR COMÚN:**
Si olvidas `ventaAdapter.notifyDataSetChanged()`, los datos se cargan pero **NO se ven en pantalla**.

---

## ✅ Resumen: Orden de Completación

| TODO | Archivo | Método | Qué Hacer |
|------|---------|--------|-----------|
| 1 | Venta.java | Constructor | Calcular total |
| 2 | Venta.java | Constructor | Asignar fecha |
| 3 | Venta.java | toMap() | Mapear campos para Firestore |
| 4 | VentaAdapter.java | onBindViewHolder() | Mostrar datos en TextViews |
| 5 | MainActivity.java | leerFormulario() | Validar y convertir con try-catch |
| 6 | MainActivity.java | validarCampos() | Verificar validaciones |
| 7 | MainActivity.java | calcularTotal() | Fórmula de total |
| 8 | MainActivity.java | guardarVentaFirestore() | Guardar en Firestore |
| 9 | MainActivity.java | cargarVentasFirestore() | Cargar y mostrar datos |

---

## 🚀 Pasos Finales

1. **Completa TODOS en orden**
2. **Compila sin errores** (Build → Build Bundle(s)/APK(s) → Build APK(s))
3. **Prueba en emulador o dispositivo:**
   - Ingresa: Libro = "Test", Cantidad = 1, Precio = 10.00
   - Presiona Registrar
   - Deberías ver la venta listada abajo
4. **Verifica en Firestore:**
   - Ve a https://console.firebase.google.com/
   - Abre tu proyecto
   - Ve a Firestore Database
   - Abre colección "ventas"
   - Deberías ver el documento con los campos correctos
5. **Toma captura de Firestore** para evidencia

---

## 📊 Criterios de Evaluación

| Criterio | Puntos |
|----------|--------|
| Firebase + conexión Firestore | 1.50 |
| Registro correcto de venta | 1.50 |
| Listado en RecyclerView | 1.25 |
| Validaciones y manejo de errores | 0.75 |
| **TOTAL** | **5.00** |

---

## 🆘 Si Tienes Problemas

### "No compila"
- Verifica que todos los TODO tengan código
- Revisa los errores en rojo en Android Studio
- Asegúrate de las llaves {} y puntos y comas ;

### "Guarda pero no se ve"
- Verificaste TODO 9? Especialmente `notifyDataSetChanged()`?
- ¿La lista estaba vacía antes?

### "Se crashea al ingresar datos"
- ¿Pusiste TODO 5 con try-catch?
- Intenta ingresar solo números

### "Firestore no se conecta"
- ¿Descargaste `google-services.json` de tu proyecto Firebase?
- ¿Lo copiaste a `app/google-services.json`?
- ¿Creaste la base de datos en Firebase?

---

## ✨ ¡Éxito en tu examen!

Completa los TODO en orden, compila frecuentemente y prueba cada funcionalidad.

**Duración recomendada por etapa:**
- TODOs 1-4: 15 minutos
- TODOs 5-7: 15 minutos
- TODOs 8-9 y pruebas: 20 minutos
- Buffer y revisión: 10 minutos
