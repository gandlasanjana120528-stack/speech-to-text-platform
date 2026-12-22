# Local Speech-to-Text Processing and Intelligent Transcript Search Platform
Upload audio, transcribe it locally with Whisper, and search transcripts with Lucene (BM25). No AWS or paid APIs.

**Stack:** HTML/CSS/JS, Java 17, Spring Boot, JPA, H2, Lucene 9, Python Whisper.

## Workflow
Browser → AudioController → AudioProcessingService → AudioStorage (uploads/) → WhisperService (ProcessBuilder → transcribe.py) → H2 → Lucene (index/).

## Install
1. JDK 17 or newer, and Maven 3.6.3 or newer (`java -version`, `mvn -v`).
2. Python 3.9–3.12, then `pip install -U openai-whisper`
3. FFmpeg: Windows `winget install ffmpeg`; macOS `brew install ffmpeg`; Ubuntu `sudo apt install ffmpeg`. Reopen the terminal.

## Run
From this folder: `mvn spring-boot:run`, then open http://localhost:8080
On Linux/macOS set `whisper.python=python3` in application.properties. The first transcription downloads the model (internet needed once).

## Use
Upload → choose a file → Upload. Search a word, or a "phrase" in quotes.

## Indexing and BM25
Each completed transcript is indexed by ID, so updates replace the old entry. The index is rebuilt from H2 at every start. BM25 scores a match higher when the term appears more often (with diminishing returns, k1=1.2), is rarer across transcripts, and is in a shorter transcript (b=0.75). Scores compare results of one query only; they are not percentages.

## H2 console
http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:./data/db`, user `sa`, empty password.

## Common errors
- Python failed / not found: set `whisper.python` to the full Python path.
- Whisper or FFmpeg missing: install as above, restart the app.
- Port 8080 busy: add `server.port=8081`.
- Database locked: stop the other running copy.

## AWS later
Implement `AudioStorage` (S3) and `SpeechRecognizer` (Transcribe). Moving H2 to DynamoDB also needs the repository and entity rewritten.
