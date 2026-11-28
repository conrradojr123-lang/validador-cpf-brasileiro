/**
 * Valida um CPF brasileiro.
 * Aceita com ou sem pontuação.
 * @param {string} cpf
 * @returns {boolean}
 */
function validarCPF(cpf) {
    cpf = cpf.replace(/[^\d]/g, '');

    if (cpf.length !== 11) return false;
    if (/^(\d)\1{10}$/.test(cpf)) return false;

    // Primeiro dígito verificador
    let soma = 0;
    for (let i = 0; i < 9; i++) {
        soma += parseInt(cpf.charAt(i)) * (10 - i);
    }
    let resto = (soma * 10) % 11;
    let digito1 = resto === 10 ? 0 : resto;

    if (digito1 !== parseInt(cpf.charAt(9))) return false;

    // Segundo dígito verificador
    soma = 0;
    for (let i = 0; i < 10; i++) {
        soma += parseInt(cpf.charAt(i)) * (11 - i);
    }
    resto = (soma * 10) % 11;
    let digito2 = resto === 10 ? 0 : resto;

    return digito2 === parseInt(cpf.charAt(10));
}

// Exemplo de uso
// console.log(validarCPF("529.982.247-25")); // true

module.exports = { validarCPF };
