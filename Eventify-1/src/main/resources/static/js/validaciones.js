// Confirmación antes de eliminar
document.addEventListener('DOMContentLoaded', function() {
    // Confirmación de eliminación
    const deleteButtons = document.querySelectorAll('.btn-delete');
    deleteButtons.forEach(btn => {
        btn.addEventListener('click', (e) => {
            if (!confirm('¿Estás seguro de que deseas eliminar este registro? Esta acción no se puede deshacer.')) {
                e.preventDefault();
            }
        });
    });
    
    // Validación del formulario de asistente
    const asistenteForm = document.getElementById('asistenteForm');
    if (asistenteForm) {
        asistenteForm.addEventListener('submit', function(e) {
            let isValid = true;
            
            // Validar nombre
            const nombre = document.getElementById('nombre');
            if (!nombre.value.trim()) {
                mostrarError(nombre, 'El nombre es obligatorio');
                isValid = false;
            } else {
                limpiarError(nombre);
            }
            
            // Validar email
            const email = document.getElementById('email');
            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!email.value.trim()) {
                mostrarError(email, 'El email es obligatorio');
                isValid = false;
            } else if (!emailRegex.test(email.value)) {
                mostrarError(email, 'Introduce un email válido');
                isValid = false;
            } else {
                limpiarError(email);
            }
            
            // Validar teléfono (opcional pero si se ingresa debe ser 9 dígitos)
            const telefono = document.getElementById('telefono');
            const telefonoRegex = /^[0-9]{9}$/;
            if (telefono.value && !telefonoRegex.test(telefono.value)) {
                mostrarError(telefono, 'El teléfono debe tener 9 dígitos');
                isValid = false;
            } else {
                limpiarError(telefono);
            }
            
            if (!isValid) {
                e.preventDefault();
            }
        });
    }
    
    // Validación del formulario de evento
    const eventoForm = document.getElementById('eventoForm');
    if (eventoForm) {
        eventoForm.addEventListener('submit', function(e) {
            let isValid = true;
            
            // Validar nombre
            const nombre = document.getElementById('nombre');
            if (!nombre.value.trim()) {
                mostrarError(nombre, 'El nombre es obligatorio');
                isValid = false;
            } else {
                limpiarError(nombre);
            }
            
            // Validar fecha
            const fecha = document.getElementById('fecha');
            if (!fecha.value) {
                mostrarError(fecha, 'La fecha es obligatoria');
                isValid = false;
            } else {
                const fechaSeleccionada = new Date(fecha.value);
                const ahora = new Date();
                if (fechaSeleccionada <= ahora) {
                    mostrarError(fecha, 'La fecha debe ser futura');
                    isValid = false;
                } else {
                    limpiarError(fecha);
                }
            }
            
            // Validar aforo
            const aforoMaximo = document.getElementById('aforoMaximo');
            if (!aforoMaximo.value || parseInt(aforoMaximo.value) < 1) {
                mostrarError(aforoMaximo, 'El aforo máximo debe ser al menos 1');
                isValid = false;
            } else {
                limpiarError(aforoMaximo);
            }
            
            // Validar precio
            const precioEntrada = document.getElementById('precioEntrada');
            if (!precioEntrada.value || parseFloat(precioEntrada.value) <= 0) {
                mostrarError(precioEntrada, 'El precio debe ser mayor que 0');
                isValid = false;
            } else {
                limpiarError(precioEntrada);
            }
            
            if (!isValid) {
                e.preventDefault();
            }
        });
    }
    
    // Cálculo dinámico del importe final en inscripciones
    const selectEvento = document.getElementById('eventoId');
    const inputDescuento = document.getElementById('descuento');
    const spanImporteFinal = document.getElementById('importeFinal');
    
    async function actualizarImporte() {
        if (selectEvento && inputDescuento && spanImporteFinal) {
            const eventoId = selectEvento.value;
            if (!eventoId) {
                spanImporteFinal.textContent = '0.00 €';
                return;
            }
            
            const descuento = parseFloat(inputDescuento.value) || 0;
            
            try {
                // Obtener precio del evento mediante fetch (AJAX)
                const response = await fetch(`/api/evento/${eventoId}/precio`);
                if (response.ok) {
                    const data = await response.json();
                    const precioBase = data.precio;
                    let importe = precioBase - descuento;
                    if (importe < 0) importe = 0;
                    spanImporteFinal.textContent = importe.toFixed(2) + ' €';
                } else {
                    spanImporteFinal.textContent = 'Error';
                }
            } catch (error) {
                console.error('Error al obtener precio:', error);
                spanImporteFinal.textContent = 'Error';
            }
        }
    }
    
    if (selectEvento) {
        selectEvento.addEventListener('change', actualizarImporte);
    }
    if (inputDescuento) {
        inputDescuento.addEventListener('input', actualizarImporte);
    }
    
    // Mostrar alertas dinámicas (las alertas se cierran automáticamente después de 5 segundos)
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });
});

// Funciones auxiliares para validación
function mostrarError(input, mensaje) {
    input.classList.add('is-invalid');
    let errorDiv = input.nextElementSibling;
    if (errorDiv && errorDiv.classList.contains('invalid-feedback')) {
        errorDiv.textContent = mensaje;
    } else {
        errorDiv = document.createElement('div');
        errorDiv.className = 'invalid-feedback';
        errorDiv.textContent = mensaje;
        input.parentNode.insertBefore(errorDiv, input.nextSibling);
    }
}

function limpiarError(input) {
    input.classList.remove('is-invalid');
    const errorDiv = input.nextElementSibling;
    if (errorDiv && errorDiv.classList.contains('invalid-feedback')) {
        errorDiv.remove();
    }
}

// Endpoint AJAX para obtener precio (debe existir en el backend)
// Nota: Este método debería estar en un controlador REST

// Validación del formulario de evento (ya incluida parcialmente, ampliar)
const eventoForm = document.getElementById('eventoForm');
if (eventoForm) {
    eventoForm.addEventListener('submit', function(e) {
        let isValid = true;
        
        // Validar nombre
        const nombre = document.getElementById('nombre');
        if (!nombre.value.trim()) {
            mostrarError(nombre, 'El nombre es obligatorio');
            isValid = false;
        } else {
            limpiarError(nombre);
        }
        
        // Validar fecha
        const fecha = document.getElementById('fecha');
        if (!fecha.value) {
            mostrarError(fecha, 'La fecha es obligatoria');
            isValid = false;
        } else {
            const fechaSeleccionada = new Date(fecha.value);
            const ahora = new Date();
            if (fechaSeleccionada <= ahora) {
                mostrarError(fecha, 'La fecha debe ser futura');
                isValid = false;
            } else {
                limpiarError(fecha);
            }
        }
        
        // Validar ubicación
        const ubicacion = document.getElementById('ubicacion');
        if (!ubicacion.value.trim()) {
            mostrarError(ubicacion, 'La ubicación es obligatoria');
            isValid = false;
        } else {
            limpiarError(ubicacion);
        }
        
        // Validar aforo
        const aforoMaximo = document.getElementById('aforoMaximo');
        if (!aforoMaximo.value || parseInt(aforoMaximo.value) < 1) {
            mostrarError(aforoMaximo, 'El aforo máximo debe ser al menos 1');
            isValid = false;
        } else {
            limpiarError(aforoMaximo);
        }
        
        // Validar precio
        const precioEntrada = document.getElementById('precioEntrada');
        if (!precioEntrada.value || parseFloat(precioEntrada.value) <= 0) {
            mostrarError(precioEntrada, 'El precio debe ser mayor que 0');
            isValid = false;
        } else {
            limpiarError(precioEntrada);
        }
        
        // Validar organizador seleccionado
        const organizadorId = document.getElementById('organizadorId');
        if (!organizadorId.value) {
            mostrarError(organizadorId, 'Debe seleccionar un organizador');
            isValid = false;
        } else {
            limpiarError(organizadorId);
        }
        
        if (!isValid) {
            e.preventDefault();
        }
    });
}

// Validación del formulario de organizador
const organizadorForm = document.getElementById('organizadorForm');
if (organizadorForm) {
    organizadorForm.addEventListener('submit', function(e) {
        let isValid = true;
        
        const nombre = document.getElementById('nombre');
        if (!nombre.value.trim()) {
            mostrarError(nombre, 'El nombre es obligatorio');
            isValid = false;
        } else {
            limpiarError(nombre);
        }
        
        const email = document.getElementById('email');
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!email.value.trim()) {
            mostrarError(email, 'El email es obligatorio');
            isValid = false;
        } else if (!emailRegex.test(email.value)) {
            mostrarError(email, 'Introduce un email válido');
            isValid = false;
        } else {
            limpiarError(email);
        }
        
        const areaResponsable = document.getElementById('areaResponsable');
        if (!areaResponsable.value.trim()) {
            mostrarError(areaResponsable, 'El área responsable es obligatoria');
            isValid = false;
        } else {
            limpiarError(areaResponsable);
        }
        
        if (!isValid) {
            e.preventDefault();
        }
    });
}