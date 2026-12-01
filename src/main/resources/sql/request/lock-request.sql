SELECT fingerprint,response_json
FROM api_request
WHERE request_key=?
FOR UPDATE
