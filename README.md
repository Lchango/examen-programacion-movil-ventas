# Examen Práctico - Programación Móvil (4to Semestre)

Aplicación Android en **Java + XML** para registrar **ventas de libros** usando **Firebase Firestore**.

## 1) Información General
- Asignatura: Programación Móvil
- Modalidad: Individual
- Duración: 60 minutos
- Puntaje: 5.00 puntos
- IDE: Android Studio

## 2) Objetivo
Completar una app de una sola pantalla (sin menú) que permita:
1. Registrar ventas de libros.
2. Guardar los datos en Firestore.
3. Listar ventas en pantalla con RecyclerView.

## 3) Requisitos Funcionales
1. Campo `Libro` (texto).
2. Campo `Cantidad` (numérico entero).
3. Campo `Precio Unitario` (numérico decimal).
4. Cálculo de `Total = Cantidad * Precio Unitario`.
5. Guardado en colección `ventas` de Firestore.
6. Listado de ventas registradas.
7. Validación mínima de campos vacíos.

## 4) Configuración de Firebase (Estudiante)
1. Ir a: `https://console.firebase.google.com/`
2. Crear proyecto Firebase (sugerido: `examen-ventas-libros-apellido`).
3. Agregar app Android.
4. Registrar el `applicationId` exacto del proyecto.
5. Descargar `google-services.json`.
6. Copiarlo en `app/google-services.json`.
7. Abrir Firestore Database y crear la base de datos.
8. Verificar que se cree/uso la colección `ventas`.

Nota:
- El repositorio incluye `app/google-services.json` de ejemplo para permitir compilación inicial.
- Para usar Firestore real, reemplazar ese archivo por el descargado desde su proyecto Firebase.
- Si Firebase no está disponible, la app activa un modo local temporal para no bloquear la prueba funcional.

## 5) Instrucciones de Completar los TODO (¡LEE ESTO PRIMERO!)

Tu examen contiene **9 TODO marcados** en el código. Debes completarlos **en orden** para que la aplicación funcione correctamente.

### 📋 Checklist Secuencial de TODO

**Orden de completación recomendado:**

1. **TODO 1 - Venta.java (línea 26-28)**
   - **Ubicación:** Constructor `Venta(String libro, int cantidad, double precioUnitario)`
   - **Tarea:** Calcula el total con la fórmula: `total = cantidad * precioUnitario`
   - **Ejemplo:** Si cantidad=2 y precio=15.50, total debe ser 31.00

2. **TODO 2 - Venta.java (línea 31-33)**
   - **Ubicación:** Mismo constructor, después del cálculo del total
   - **Tarea:** Asigna la fecha y hora actual a `fechaRegistro` usando `Timestamp.now()`
   - **Ejemplo:** `fechaRegistro = Timestamp.now();`

3. **TODO 3 - Venta.java (línea 39-51)**
   - **Ubicación:** Método `toMap()`
   - **Tarea:** Mapea los campos de la venta a un diccionario que Firestore entienda:
     ```
     data.put("libro", libro);
     data.put("cantidad", cantidad);
     data.put("precioUnitario", precioUnitario);
     data.put("total", total);
     data.put("fechaRegistro", fechaRegistro);
     ```
   - **Por qué:** Firestore necesita estos campos exactamente con estos nombres

4. **TODO 4 - VentaAdapter.java (línea 35-47)**
   - **Ubicación:** Método `onBindViewHolder` de la clase `VentaAdapter`
   - **Tarea:** Muestra los datos en los 3 TextView:
     - `holder.tvLibro` → nombre del libro
     - `holder.tvDetalle` → formato: "Cantidad: X | Precio: $Y.YY"
     - `holder.tvTotal` → formato: "Total: $Z.ZZ"
   - **Ejemplo:** Para un libro "Java 101" con 3 unidades a $25.50 c/u:
     - tvLibro: "Java 101"
     - tvDetalle: "Cantidad: 3 | Precio: $25.50"
     - tvTotal: "Total: $76.50"

5. **TODO 5 - MainActivity.java (línea 83-87)**
   - **Ubicación:** Método `leerFormulario()`
   - **Tarea:** Valida que los campos no estén vacíos y maneja excepciones numéricas:
     ```java
     try {
         int cantidad = Integer.parseInt(cantidadTxt);
         double precio = Double.parseDouble(precioTxt);
         if (TextUtils.isEmpty(libro) || cantidad <= 0 || precio <= 0) {
             return null;
         }
         // resto del código...
     } catch (NumberFormatException e) {
         return null;
     }
     ```
   - **Por qué:** Si el usuario ingresa letras en cantidad o precio, la app se bloquearía sin esta protección

6. **TODO 6 - MainActivity.java (línea 104-113)**
   - **Ubicación:** Método `validarCampos()`
   - **Tarea:** Completa las validaciones:
     - ✓ Libro no está vacío
     - ✓ Cantidad no está vacío y es > 0
     - ✓ Precio no está vacío y es > 0
   - **Nota:** Este método YA tiene el código, pero asegúrate de que está correcto

7. **TODO 7 - MainActivity.java (línea 117-119)**
   - **Ubicación:** Método `calcularTotal()`
   - **Tarea:** Implementa: `return cantidad * precioUnitario;`
   - **Sencillo:** Solo una línea

8. **TODO 8 - MainActivity.java (línea 123-134)**
   - **Ubicación:** Método `guardarVentaFirestore()`
   - **Tarea:** Guarda la venta en Firestore:
     ```java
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
   - **Importante:** Después de guardar, debe limpiar el formulario y recargar la lista

9. **TODO 9 - MainActivity.java (línea 138-150)**
   - **Ubicación:** Método `cargarVentasFirestore()`
   - **Tarea:** Consulta y carga las ventas desde Firestore:
     ```java
     Task<QuerySnapshot> task = db.collection("ventas").get();
     task.addOnSuccessListener(queryDocumentSnapshots -> {
         ventas.clear();
         for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
             Map<String, Object> map = document.getData();
             ventas.add(Venta.fromMap(document.getId(), map));
         }
         ventaAdapter.notifyDataSetChanged();
     }).addOnFailureListener(e ->
         Toast.makeText(this, "Error al cargar ventas", Toast.LENGTH_SHORT).show());
     ```
   - **Importante:** Llama a `ventaAdapter.notifyDataSetChanged()` para actualizar la lista en pantalla

---

## 6) Archivos con TODO (referencia técnica)
- `app/src/main/java/com/teclemas/examensegundoparcial/models/Venta.java`
  - TODO 1, TODO 2, TODO 3
- `app/src/main/java/com/teclemas/examensegundoparcial/ui/adapters/VentaAdapter.java`
  - TODO 4
- `app/src/main/java/com/teclemas/examensegundoparcial/ui/activities/MainActivity.java`
  - TODO 5, TODO 6, TODO 7, TODO 8, TODO 9

## 7) Rúbrica (5.00 puntos)
1. Firebase + conexión Firestore: **1.50**
2. Registro correcto de venta: **1.50**
3. Listado en RecyclerView: **1.25**
4. Validaciones y manejo básico de errores: **0.75**

## 8) Evidencias de Entrega (Estudiante)
1. Proyecto compilable.
2. Código TODO completado.
3. Captura de Firestore con al menos 1 venta guardada.
4. Deben subir el repositorio del examen en su github personal y facilitarme el enlace del proyecto pegarlo en el examen.

## 9) Checklist de Revisión (Docente)
1. Compila sin errores.
2. `google-services.json` correctamente ubicado.
3. Guarda documento en `ventas`.
4. Documento contiene: `libro`, `cantidad`, `precioUnitario`, `total`, `fechaRegistro`.
5. Lista muestra datos de Firestore.
6. No guarda con campos vacíos y muestra mensaje.

## 10) Nota
No se evalúa menú, autenticación, edición ni eliminación.
El enfoque es conectividad Firebase + lógica básica de registro/listado.
