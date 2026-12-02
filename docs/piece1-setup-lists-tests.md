# Piece 1 – Setup lists: test calls

Base URL: `https://192.168.57.10/openmrs/ws/rest/v1/surgicalwaitinglist`
Auth: Basic auth with a Bahmni admin user. `-k` = accept the self-signed certificate.
Put the password in single quotes so `$` is not eaten by the shell.
In Postman: Import → Raw text → paste a curl line. Turn off "SSL certificate verification" in Postman settings.

```bash
B=https://192.168.57.10/openmrs/ws/rest/v1/surgicalwaitinglist
A='-k -u superman:YOUR_PASSWORD -H Content-Type:application/json'
```

## 1. Department
```bash
curl $A -X POST $B/department -d '{"name":"General Surgery","description":"GS"}'
curl $A -X POST $B/department -d '{"name":"Orthopaedics"}'
curl $A $B/department
curl $A -X POST $B/department -d '{"name":"general surgery"}'      # expect 400: duplicate
```

## 2. Category (target days per surgery type)
```bash
curl $A -X POST $B/category -d '{"name":"Cat 1","surgeryType":"DAYCARE","targetDays":90,"sortOrder":1}'
curl $A -X POST $B/category -d '{"name":"Cat 2","surgeryType":"DAYCARE","targetDays":365,"sortOrder":2}'
curl $A "$B/category?surgeryType=DAYCARE"
curl $A -X POST $B/category -d '{"name":"Cat X","surgeryType":"DAYCARE","targetDays":0}'   # expect 400
```

## 3. Procedure (copy uuids from the answers above)
```bash
curl $A -X POST $B/procedure -d '{"name":"Inguinal hernia repair","department":"<dept-uuid>","defaultSurgeryType":"DAYCARE","defaultCategory":"<cat1-uuid>"}'
curl $A "$B/procedure?department=<dept-uuid>"
curl $A "$B/procedure?q=hernia"
curl $A -X POST $B/procedure -d '{"name":"Hip replacement","department":"<dept-uuid>","defaultSurgeryType":"ELECTIVE","defaultCategory":"<cat1-uuid>"}'  # expect 400: category is DAYCARE
```

## 4. Reasons (one table, five lists)
reasonType: `PRIORITY`, `NOT_READY`, `POSTPONEMENT`, `CANCELLATION`, `REMOVAL`
```bash
curl $A -X POST $B/reason -d '{"name":"Malignancy suspected","reasonType":"PRIORITY"}'
curl $A -X POST $B/reason -d '{"name":"Financial","reasonType":"NOT_READY"}'
curl $A -X POST $B/reason -d '{"name":"Patient sick","reasonType":"POSTPONEMENT"}'
curl $A -X POST $B/reason -d '{"name":"No bed","reasonType":"CANCELLATION"}'
curl $A -X POST $B/reason -d '{"name":"Operated elsewhere","reasonType":"REMOVAL"}'
curl $A "$B/reason?reasonType=REMOVAL"
```

## 5. Update, retire, un-retire, full view
```bash
curl $A -X POST $B/category/<uuid> -d '{"targetDays":120}'          # update one field
curl $A -X DELETE "$B/reason/<uuid>?reason=no longer used"           # retire (hidden from lists)
curl $A "$B/reason?includeAll=true"                                  # shows retired too
curl $A -X POST $B/reason/<uuid> -d '{"retired":false}'              # un-retire
curl $A "$B/department/<uuid>?v=full"                                # adds auditInfo (who/when)
curl $A -X DELETE "$B/department/<uuid>?purge=true"                  # delete for good (fails if a procedure uses it)
```

## 6. Privileges
- Without login: expect 401.
- A user with only `View Surgical Waiting List`: GET works, POST/DELETE give 403.
- Changing setup lists needs `Manage Surgical Waiting List Setup`.

## Database check (inside `vagrant ssh`)
```bash
mysql -uroot -p openmrs -e "show tables like 'swl_%'; select * from swl_department;"
```
