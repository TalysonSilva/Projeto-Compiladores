programa Exemplo;
variaveis
    idade: inteiro;
    altura: real;
    nome: texto;
inicio
    idade := 24;
    altura := 1.75;
    nome := 'Talyson';

    se idade >= 18 entao
        escreva('Maior de idade')
    senao
        escreva('Menor de idade');

    enquanto idade > 0 faca
    inicio
        idade := idade - 1;
    fim;
fim.
