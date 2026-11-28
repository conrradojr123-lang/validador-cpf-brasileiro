<?php

/**
 * Valida um CPF brasileiro.
 * Aceita com ou sem pontuação.
 */
function validarCPF($cpf) {
    $cpf = preg_replace('/[^0-9]/', '', $cpf);

    if (strlen($cpf) != 11) {
        return false;
    }

    // Verifica se todos os dígitos são iguais
    if (preg_match('/(\d)\1{10}/', $cpf)) {
        return false;
    }

    // Primeiro dígito verificador
    $soma = 0;
    for ($i = 0; $i < 9; $i++) {
        $soma += intval($cpf[$i]) * (10 - $i);
    }
    $resto = ($soma * 10) % 11;
    $digito1 = ($resto == 10) ? 0 : $resto;

    if ($digito1 != intval($cpf[9])) {
        return false;
    }

    // Segundo dígito verificador
    $soma = 0;
    for ($i = 0; $i < 10; $i++) {
        $soma += intval($cpf[$i]) * (11 - $i);
    }
    $resto = ($soma * 10) % 11;
    $digito2 = ($resto == 10) ? 0 : $resto;

    return $digito2 == intval($cpf[10]);
}

// Exemplo de uso:
// var_dump(validarCPF("529.982.247-25")); // bool(true)
