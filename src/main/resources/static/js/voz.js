// =====================================
// SIGRES - RECONOCIMIENTO DE VOZ
// =====================================

const modal = document.getElementById("modalPrestamo");
const btnNuevo = document.getElementById("btnNuevoPrestamo");
const btnCerrar = document.getElementById("cerrarModal");

const btnRapido = document.getElementById("modoRapido");
const btnGuiado = document.getElementById("modoGuiado");
const btnEscuchar = document.getElementById("btnEscuchar");

const mensaje = document.getElementById("mensajeVoz");
const textoReconocido = document.getElementById("textoReconocido");

const nombre = document.getElementById("nombreApellido");
const destinatario = document.getElementById("tipoDestinatario");
const fecha = document.getElementById("fechaPrestamo");
const elementos = document.getElementById("elementos");

let modo = "";
let pasoGuiado = 0;

const pasos = [
    {
        pregunta: "Decí el nombre y apellido de la persona.",
        campo: nombre
    },
    {
        pregunta: "Decí si es estudiante o docente.",
        campo: destinatario
    },
    {
        pregunta: "Decí qué elemento o elementos se prestan.",
        campo: elementos
    }
];

// Fecha de hoy por defecto
fecha.value = new Date().toLocaleDateString("en-CA");

// Abrir ventana
btnNuevo.addEventListener("click", () => {
    modal.style.display = "flex";
});

// Cerrar ventana
btnCerrar.addEventListener("click", () => {
    modal.style.display = "none";
});

// Elegir modo rápido
btnRapido.addEventListener("click", () => {
    modo = "rapido";
    mensaje.textContent =
        "Decí todos los datos del préstamo en una sola frase.";
    textoReconocido.textContent = "";
});

// Elegir modo guiado
btnGuiado.addEventListener("click", () => {
    modo = "guiado";
    pasoGuiado = 0;

    nombre.value = "";
    destinatario.value = "";
    elementos.value = "";

    mensaje.textContent = pasos[pasoGuiado].pregunta;
    textoReconocido.textContent =
        "La fecha se completará automáticamente con la fecha de hoy.";
});

// Reconocimiento de voz
const SpeechRecognition =
    window.SpeechRecognition || window.webkitSpeechRecognition;

let reconocimiento;

if (SpeechRecognition) {

    reconocimiento = new SpeechRecognition();

    reconocimiento.lang = "es-AR";
    reconocimiento.continuous = false;
    reconocimiento.interimResults = false;

    reconocimiento.onstart = () => {
        btnEscuchar.textContent = "Escuchando...";
        btnEscuchar.disabled = true;
    };

    reconocimiento.onresult = (event) => {

        const texto = event.results[0][0].transcript;

        textoReconocido.textContent = "Escuché: " + texto;

        if (modo === "rapido") {
            procesarRegistroRapido(texto);
        }

        if (modo === "guiado") {
            procesarRegistroGuiado(texto);
        }
    };

    reconocimiento.onerror = (event) => {
        mensaje.textContent =
            "No pude reconocer la voz. Intentá nuevamente.";
        console.error("Error de reconocimiento:", event.error);
    };

    reconocimiento.onend = () => {
        btnEscuchar.textContent = "Comenzar a hablar";
        btnEscuchar.disabled = false;
    };

} else {

    mensaje.textContent =
        "Tu navegador no admite reconocimiento de voz. Utilizá Google Chrome.";
    btnEscuchar.disabled = true;
}

// Botón para hablar
btnEscuchar.addEventListener("click", () => {

    if (!reconocimiento) {
        alert("El reconocimiento de voz no está disponible.");
        return;
    }

    if (!modo) {
        alert("Primero elegí registro rápido o guiado.");
        return;
    }

    reconocimiento.start();
});

// Procesar registro rápido
function procesarRegistroRapido(texto) {

    const textoLimpio = texto.trim();

    const tipo = textoLimpio.match(
        /\b(docente|estudiante|alumno|alumna)\b/i
    );

    if (tipo) {
        const valor = tipo[0].toLowerCase();

        destinatario.value =
            valor === "docente" ? "Docente" : "Estudiante";
    }

    const nombreEncontrado = textoLimpio.match(
        /(?:para|nombre)\s+(.+?)(?=,?\s+(?:docente|estudiante|alumno|alumna)\b)/i
    );

    if (nombreEncontrado) {
        nombre.value = nombreEncontrado[1]
            .replace(/[, ]+$/, "")
            .trim();
    }

    const elementosEncontrados = textoLimpio.match(
        /elementos?\s+(?:son\s+|es\s+|:?\s*)(.+)$/i
    );

    if (elementosEncontrados) {
        elementos.value = elementosEncontrados[1].trim();
    }

    fecha.value = new Date().toLocaleDateString("en-CA");

    mensaje.textContent =
        "Revisá los datos reconocidos y corregí lo que haga falta.";
}

// Procesar registro guiado
function procesarRegistroGuiado(texto) {

    const paso = pasos[pasoGuiado];

    if (!paso) return;

    if (pasoGuiado === 0) {
        paso.campo.value = texto.trim();
    }

    if (pasoGuiado === 1) {

        const valor = texto.toLowerCase();

        if (valor.includes("docente")) {
            destinatario.value = "Docente";
        } else if (
            valor.includes("estudiante") ||
            valor.includes("alumno") ||
            valor.includes("alumna")
        ) {
            destinatario.value = "Estudiante";
        } else {
            mensaje.textContent =
                "No reconocí el destinatario. Decí docente o estudiante.";
            return;
        }
    }

    if (pasoGuiado === 2) {
        paso.campo.value = texto.trim();
    }

    pasoGuiado++;

    if (pasoGuiado < pasos.length) {

        mensaje.textContent = pasos[pasoGuiado].pregunta;

    } else {

        mensaje.textContent =
            "¡Datos completados! Revisá el préstamo antes de guardarlo.";

        fecha.value = new Date().toLocaleDateString("en-CA");
        modo = "";
    }
}