Popsání řešení BFS:
Pro implementaci bfs je třeba využít frontu. Do fronty vždy přidáme hlavní uzel ten odebereme a přidáme jeho potomky. To celé opakujeme dokud nenajdeme požadované řešení (všechny kotouče v tyči C).
Při každém vytvoření potomka stromu si po provedení tahu přidáme do jeho dat vygenerovaný stav hry (rozmíštění kotoučů na tyčích). Pokud jsme při prohledávání narazili na řešení vypíšeme jak jsme se k řešní dostali
pomocí dat v uzulu a refernce rodic, kterou si drží každý rodič.

Popsaní řešení DFS:
Řešení je velice podobné, akorát místo fronty využijeme zásobník. To bude mít za výsledek že strom bude pravděpodobně poměrně trochu nevyvážený.

generace tahů:
Bohužel při generaci tahů mě nenapadlo nějaké lepší a efektivnější řešení. Uvědomuji si že tento problém řeším asi nejhorším možným způsobem, který vůbec jde (časté větvení a v určitých místech se opakuje kód).
Nicméně Hlavní princip spočívá v tom že se nejdříve z tyčí vybírají postupně kotouče (začíná se od nejmenšího). S dotyčným kotoučem pak máme 2 možnosti jak táhnout. V programu vnitřně postupně možnosti provedu
a každou otestuji jestli byli dodržena pravidla (vetší nesmí být umístěn na větší, smí se táhnout s kotouči které jsou aktuálně na vrcholu). Následně otestuji jestli jsem tento tah už neprováděl dříve
(posouvám se v stromu až ke kořenu). Pakliže některý z testů selže přesunu se na další kotouč dokud nenajdu požadovaný tah.

Celý popis implementace je možné nalézt v javadoc či kontraktech metod.



Pro implementaci BFS je třeba využít frontu. Do fronty vždy přidáme hlavní uzel, ten odebereme a přidáme jeho potomky. To celé opakujeme, dokud nenajdeme požadované řešení (všechny kotouče v tyči C).
Při každém vytvoření potomka stromu si po provedení tahu přidáme do jeho dat vygenerovaný stav hry (rozmístění kotoučů na tyčích). Pokud jsme při prohledávání narazili na řešení, vypíšeme,
jak jsme se k řešení dostali, pomocí dat v uzlu a reference rodiče, kterou si každý rodič udržuje.

Popis řešení DFS:
Řešení je velice podobné, akorát místo fronty využijeme zásobník. To bude mít za výsledek, že strom bude pravděpodobně poměrně nevyvážený.

Generace tahů:
Bohužel při generaci tahů mě nenapadlo nějaké lepší a efektivnější řešení. Uvědomuji si, že tento problém řeším asi nejhorším možným způsobem, který vůbec jde (časté větvení a v určitých místech se opakuje kód).
Nicméně hlavní princip spočívá v tom, že se nejdříve z tyčí vybírají postupně kotouče (začíná se od nejmenšího). S dotyčným kotoučem pak máme 2 možnosti, jak táhnout. V programu vnitřně postupně možnosti provedu a
každou otestuji, jestli byla dodržena pravidla (větší nesmí být umístěn na menší, smí se táhnout s kotouči, které jsou aktuálně na vrcholu). Následně otestuji, jestli jsem tento tah už neprováděl dříve
(posouvám se v stromu až ke kořenu). Pokud některý z testů selže, přesunu se na další kotouč, dokud nenajdu požadovaný tah.

Celý popis implementace je možné nalézt v Javadocu či kontraktech metod.

Proces spuštění:
Uživatel si rozbalí zip. V místě, kde se nachází soubor Run.sh, si zobrazí terminál a soubor spustí příkazem bash Run.sh. Následně by měl vidět výpis s řešením hanojských věží pomocí BFS a DFS.