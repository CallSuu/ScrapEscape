INSERT INTO api_request(request_key,fingerprint)
VALUES (?,?)
ON DUPLICATE KEY UPDATE request_key=request_key
