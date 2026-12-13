# Cuadre | Conciliación de cobros

Al cerrar caja, el registro de ventas puede diferir del reporte de la pasarela de pago. Cuadre cruza ambas fuentes por referencia y separa duplicados, faltantes y diferencias de importe. Funciona sin enviar archivos a internet.

## Ejecutar con Java 27 y Maven 3.9

```sh
mvn verify
java -jar target/cuadre-csv.jar ejemplo.txt cobros.csv
```

## Formato y decisiones

El primer archivo contiene ventas y el segundo cobros. Ambos usan `referencia;importe` sin cabecera, comillas ni separadores de miles. Solo se admite una moneda por ejecución, con importes positivos o cero y hasta dos decimales. Se acepta punto o coma decimal.

Añade `--gui` al comando para abrir una tabla ordenable de Swing o redirige la salida de consola a un nuevo archivo. Con los ejemplos, P100 coincide y se omite. P101 difiere, P102 carece de cobro, P103 se repite y P104 carece de venta. Se usa BigDecimal para evitar errores de coma flotante. Las referencias duplicadas requieren revisión manual.
