programa EntradaLogica;
variaveis
    numero: inteiro;
    mensagem: texto;
inicio
    leia(numero);
    mensagem := 'D''agua';
    se nao numero = 0 e numero >= 1 ou numero < 0 entao
        escreva(mensagem)
    senao
        escreva('Zero');
    enquanto numero > 0 faca
    inicio
        numero := numero - 1;
        escreva(numero)
    fim
fim.
