import base64,sys
from pathlib import Path
from cryptography.hazmat.primitives import hashes,serialization
from cryptography.hazmat.primitives.asymmetric import padding
code=(sys.argv[1] if len(sys.argv)>1 else input("Cihaz kodu: ")).strip().upper()
payload=f"MARKETPOS|{code}|FULL".encode()
key=serialization.load_pem_private_key(Path(__file__).with_name("license_private_key.pem").read_bytes(),password=None)
sig=key.sign(payload,padding.PKCS1v15(),hashes.SHA256())
enc=lambda b: base64.urlsafe_b64encode(b).decode().rstrip("=")
print(enc(payload)+"."+enc(sig))
