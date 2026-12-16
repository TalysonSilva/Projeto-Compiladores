program Exemplo;
var
    idade: integer;
    altura: real;
    nome: string;
begin
    idade := 24;
    altura := 1.75;
    nome := 'Talyson';

    if idade >= 18 then
        write('Maior de idade')
    else
        write('Menor de idade');

    while idade > 0 do
    begin
        idade := idade - 1;
    end;
end.
