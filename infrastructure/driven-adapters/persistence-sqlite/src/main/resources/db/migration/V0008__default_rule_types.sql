-- The predefined keyword rules (parking, fuel, subscriptions, utilities, telecom) set a category but no type, so the
-- movements they matched stayed "unclassified" (the type decides that). They now also set the type "purchase".
-- Only predefined rules that still have no type are touched; a rule the user gave a type is left as it is.

UPDATE classification_rule
SET transaction_type = 'PURCHASE', updated_at = strftime('%Y-%m-%dT%H:%M:%fZ', 'now'), version = version + 1
WHERE builtin = 1
  AND deleted_at IS NULL
  AND match_mode = 'CONTAINS'
  AND sign = 'OUT'
  AND transaction_type IS NULL
  AND pattern IN ('PARQUEADERO', 'ESTACIONAMIENTO', 'ESTACION DE SERVICIO', 'COMBUSTIBLE', 'SUSCRIPCION',
                  'SERVICIOS PUBLICOS', 'TELECOMUNICACIONES');
