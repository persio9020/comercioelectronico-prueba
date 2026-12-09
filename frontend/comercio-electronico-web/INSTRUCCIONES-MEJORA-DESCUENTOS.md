# Mejora de descuentos en creación de pedidos

## Archivos
Reemplazar los tres archivos del componente Pedidos conservando sus rutas:
- `src/app/features/pedidos/pedidos.component.ts`
- `src/app/features/pedidos/pedidos.component.html`
- `src/app/features/pedidos/pedidos.component.css`

## Comportamiento
- La pantalla presenta subtotal y escenarios informativos del 10 % promocional y 50 % aleatorio.
- Muestra el 5 % adicional como escenario condicional para cliente frecuente, calculado sobre el saldo después del descuento principal.
- El 10 % y el 50 % se muestran como escenarios excluyentes.
- Se aclara que la elegibilidad depende de la ventana promocional configurada en backend y que el 50 % se asigna aleatoriamente con probabilidad del 50 %.
- Al crear el pedido, la notificación presenta el descuento y total definitivos devueltos por backend.

## Importante
No se modifica ni se duplica la lógica de descuentos del backend. Los importes mostrados antes de crear son estimaciones y el servidor conserva la autoridad sobre vigencia, aleatoriedad y condición de cliente frecuente.

## Validación
Desde `frontend/comercio-electronico-web`, ejecutar:
```powershell
npm run build
```
