/**
 * Validador de CPF - Tecnologia Brasileira
 */
public class ValidadorCPF {

    public static boolean validarCPF(String cpf) {
        cpf = cpf.replaceAll("[^0-9]", "");

        if (cpf.length() != 11) return false;
        if (cpf.matches("(\\d)\\1{10}")) return false;

        // Primeiro dígito verificador
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }
        int resto = (soma * 10) % 11;
        int digito1 = (resto == 10) ? 0 : resto;

        if (digito1 != Character.getNumericValue(cpf.charAt(9))) return false;

        // Segundo dígito verificador
        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }
        resto = (soma * 10) % 11;
        int digito2 = (resto == 10) ? 0 : resto;

        return digito2 == Character.getNumericValue(cpf.charAt(10));
    }

    public static void main(String[] args) {
        System.out.println(validarCPF("529.982.247-25")); // true
        System.out.println(validarCPF("111.111.111-11")); // false
    }
}
