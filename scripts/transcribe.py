import contextlib, json, shutil, sys

def main():
    if not shutil.which("ffmpeg"):
        return {"error": "FFmpeg is not installed or not on PATH"}
    try:
        import whisper
    except ImportError:
        return {"error": "Whisper is missing. Run: pip install openai-whisper"}
    try:
        # keep stdout clean so Java receives only JSON
        with contextlib.redirect_stdout(sys.stderr):
            audio = whisper.load_audio(sys.argv[1])
            result = whisper.load_model(sys.argv[2]).transcribe(audio, fp16=False)
        text = result["text"].strip()
        if not text:
            return {"error": "No speech was detected"}
        return {"text": text, "duration": len(audio) / 16000}
    except Exception as e:
        return {"error": f"Could not transcribe (unsupported or corrupted file?): {e}"}

print(json.dumps(main()))
