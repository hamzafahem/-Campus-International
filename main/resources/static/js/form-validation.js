/**
 * FORM VALIDATION
 */

document.addEventListener('DOMContentLoaded', function () {
    const forms = document.querySelectorAll('form[data-validate]');

    forms.forEach(form => {
        form.addEventListener('submit', function (e) {
            if (!validateForm(this)) {
                e.preventDefault();
            }
        });

        // Real-time validation
        const inputs = form.querySelectorAll('input, select, textarea');
        inputs.forEach(input => {
            input.addEventListener('blur', function () {
                validateField(this);
            });

            input.addEventListener('input', function () {
                if (this.classList.contains('error')) {
                    validateField(this);
                }
            });
        });
    });
});

/**
 * Validate entire form
 */
function validateForm(form) {
    let isValid = true;
    const inputs = form.querySelectorAll('input[required], select[required], textarea[required]');

    inputs.forEach(input => {
        if (!validateField(input)) {
            isValid = false;
        }
    });

    return isValid;
}

/**
 * Validate single field
 */
function validateField(field) {
    const value = field.value.trim();
    const fieldName = field.name;
    let errorMessage = '';

    // Remove previous error
    clearFieldError(field);

    // Required validation
    if (field.hasAttribute('required') && !value) {
        errorMessage = 'Ce champ est obligatoire';
    }

    // Email validation
    else if (field.type === 'email' && value) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(value)) {
            errorMessage = 'Email invalide';
        }
    }

    // Phone validation (Moroccan)
    else if (field.dataset.validation === 'phone' && value) {
        const phoneRegex = /^(\+212|0)[567]\d{8}$/;
        if (!phoneRegex.test(value)) {
            errorMessage = 'Numéro de téléphone invalide (ex: 0661234567)';
        }
    }

    // CIN validation
    else if (field.dataset.validation === 'cin' && value) {
        const cinRegex = /^[A-Z]{1,2}\d{5,6}$/;
        if (!cinRegex.test(value)) {
            errorMessage = 'Format CIN invalide (ex: BJ485499)';
        }
    }

    // Number validation
    else if (field.type === 'number' && value) {
        const num = parseFloat(value);
        const min = field.min ? parseFloat(field.min) : null;
        const max = field.max ? parseFloat(field.max) : null;

        if (isNaN(num)) {
            errorMessage = 'Veuillez entrer un nombre valide';
        } else if (min !== null && num < min) {
            errorMessage = `La valeur minimum est ${min}`;
        } else if (max !== null && num > max) {
            errorMessage = `La valeur maximum est ${max}`;
        }
    }

    // Min length validation
    else if (field.minLength && value && value.length < field.minLength) {
        errorMessage = `Minimum ${field.minLength} caractères requis`;
    }

    // Max length validation
    else if (field.maxLength && value && value.length > field.maxLength) {
        errorMessage = `Maximum ${field.maxLength} caractères autorisés`;
    }

    if (errorMessage) {
        showFieldError(field, errorMessage);
        return false;
    }

    return true;
}

/**
 * Show field error
 */
function showFieldError(field, message) {
    field.classList.add('error');

    const errorElement = document.createElement('span');
    errorElement.className = 'form-error';
    errorElement.textContent = message;

    field.parentNode.appendChild(errorElement);
}

/**
 * Clear field error
 */
function clearFieldError(field) {
    field.classList.remove('error');

    const errorElement = field.parentNode.querySelector('.form-error');
    if (errorElement) {
        errorElement.remove();
    }
}

/**
 * Calculate reste automatically
 */
document.addEventListener('DOMContentLoaded', function () {
    const montantInput = document.getElementById('montant');
    const resteInput = document.getElementById('reste');
    const paysSelect = document.getElementById('pays-select');
    const typeFraisSelect = document.getElementById('type-frais-select');

    if (montantInput && resteInput && paysSelect && typeFraisSelect) {
        // Define default "reste" values by country/type
        const resteDefaults = {
            'FRANCE': 7000,
            'ESPAGNE': 6000,
            'UK': 6000,
            'CHINE': 0,
            'CHYPRE': 0,
            'USA': 0
        };

        function calculateReste() {
            const pays = paysSelect.value;
            const montant = parseFloat(montantInput.value) || 0;
            const defaultReste = resteDefaults[pays] || 0;

            const reste = defaultReste - montant;
            resteInput.value = Math.max(0, reste).toFixed(2);
        }

        montantInput.addEventListener('input', calculateReste);
        paysSelect.addEventListener('change', calculateReste);
    }
});