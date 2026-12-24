package com.stt.search;
import com.stt.entity.Transcript;
import com.stt.repository.TranscriptRepository;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.search.similarities.BM25Similarity;
import org.apache.lucene.store.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.*;
import org.springframework.stereotype.Component;
import org.springframework.util.FileSystemUtils;
import java.nio.file.Path;
@Component
public class LuceneIndexService implements ApplicationRunner {
  @Value("${app.index-dir}") String dir;
  private final TranscriptRepository repo;
  private final StandardAnalyzer analyzer=new StandardAnalyzer();
  private Directory directory; private IndexWriter writer;
  public LuceneIndexService(TranscriptRepository repo){this.repo=repo;}
  /** Rebuilds from H2 at every start, which also repairs a missing or corrupted index. */
  public void run(ApplicationArguments args) throws Exception {
    FileSystemUtils.deleteRecursively(Path.of(dir));
    directory=FSDirectory.open(Path.of(dir));
    writer=new IndexWriter(directory,new IndexWriterConfig(analyzer).setSimilarity(new BM25Similarity(1.2f,0.75f)));
    writer.commit();
    for(Transcript t:repo.findByTranscriptionStatus("COMPLETED")) index(t);
  }
  public synchronized void index(Transcript t) throws Exception {
    Document d=new Document();
    d.add(new StringField("id",t.id.toString(),Field.Store.YES));
    d.add(new StringField("owner",String.valueOf(t.ownerId),Field.Store.NO));
    d.add(new TextField("fileName",t.fileName,Field.Store.YES));
    d.add(new TextField("text",t.transcriptText,Field.Store.YES));
    writer.updateDocument(new Term("id",t.id.toString()),d); // replaces, so no duplicates
    writer.commit();
  }
  public Directory directory(){return directory;}
  public StandardAnalyzer analyzer(){return analyzer;}
}
