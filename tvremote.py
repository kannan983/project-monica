import asyncio, sys, time
from pathlib import Path
from androidtvremote2 import AndroidTVRemote

HOST = "10.42.0.15"
DIR = Path(__file__).parent
CODE_FILE = DIR / "pair_code.txt"


def remote():
    return AndroidTVRemote("laptop", str(DIR / "cert.pem"), str(DIR / "key.pem"), HOST)


async def pair():
    r = remote()
    await r.async_generate_cert_if_missing()
    await r.async_start_pairing()
    print("Code shown on TV; waiting for", CODE_FILE, flush=True)
    CODE_FILE.unlink(missing_ok=True)
    while not CODE_FILE.exists():
        await asyncio.sleep(1)
    await r.async_finish_pairing(CODE_FILE.read_text().strip())
    CODE_FILE.unlink()
    print("Paired", flush=True)


async def keys(names):
    r = remote()
    await r.async_connect()
    for k in names:
        r.send_key_command(k)  # e.g. DPAD_UP, DPAD_CENTER, BACK, HOME
        await asyncio.sleep(0.4)
    r.disconnect()


if __name__ == "__main__":
    asyncio.run(pair() if sys.argv[1] == "pair" else keys(sys.argv[2:]))
