# 004: Inloggning med JWT

## Sammanhang
API:et behöver tre roller utan serversessioner. Riktig e-legitimation ingår inte.

## Val
- Användarnamn och lösenord (BCrypt) ger en JWT signerad med HS256, giltig i 60 minuter.
- Verifieringen görs med Spring Securitys resource server, utan separat JWT-bibliotek.
- Hemligheten läses från `JWT_SECRET`. Appen startar inte om den är kortare än 32 tecken.

## Konsekvenser
- Ingen refresh-token och ingen utloggning. En token gäller tills den går ut eller kontot tas bort.
- Med HS256 kan den som verifierar en token också skapa en. Vid flera tjänster bör man byta till RS256.
- Det finns ingen spärr mot upprepade inloggningsförsök.
