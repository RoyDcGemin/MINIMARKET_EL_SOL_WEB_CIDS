/* ============================================================================
   app.js - Utilidades del frontend (validacion ligera y confirmaciones)
   ============================================================================ */

/**
 * Pide confirmacion antes de ejecutar una accion destructiva (eliminar).
 * Uso en las vistas:
 *   <form action="..." method="post" onsubmit="return confirmarEliminacion(this, 'mensaje')">
 */
function confirmarEliminacion(formulario, mensaje) {
    return window.confirm(mensaje || "Esta seguro de que desea eliminar el registro?");
}

/**
 * Alterna la visibilidad de un campo de contrasena.
 * El boton lleva data-objetivo con el id del input y aria-pressed para el
 * estado. Se usa en login, registro y cambio de contrasena.
 */
function inicializarVerClave() {
    var botones = document.querySelectorAll(".btn-ver-clave");
    botones.forEach(function (boton) {
        boton.addEventListener("click", function () {
            var entrada = document.getElementById(boton.getAttribute("data-objetivo"));
            if (!entrada) {
                return;
            }
            var visible = entrada.type === "text";
            entrada.type = visible ? "password" : "text";
            boton.setAttribute("aria-pressed", visible ? "false" : "true");
            boton.textContent = visible ? "Ver" : "Ocultar";
            var etiqueta = (visible ? "Mostrar " : "Ocultar ") + (boton.getAttribute("data-etiqueta") || "contrasena");
            boton.setAttribute("aria-label", etiqueta);
            boton.setAttribute("title", etiqueta);
            entrada.focus();
        });
    });
}

/**
 * Oculta automaticamente los mensajes flash de exito despues de unos segundos
 * para no entorpecer la lectura de la pagina.
 */
document.addEventListener("DOMContentLoaded", function () {
    inicializarVerClave();

    var mensajes = document.querySelectorAll(".mensaje-exito");
    mensajes.forEach(function (mjs) {
        setTimeout(function () {
            mjs.style.transition = "opacity .4s ease";
            mjs.style.opacity = "0";
            setTimeout(function () { mjs.remove(); }, 450);
        }, 6000);
    });
});