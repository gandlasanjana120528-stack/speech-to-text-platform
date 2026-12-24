package com.stt.search;
import com.stt.dto.SearchResultDTO;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.search.highlight.*;
import org.apache.lucene.search.similarities.BM25Similarity;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class TranscriptSearchService {
  private final LuceneIndexService index;
  public TranscriptSearchService(LuceneIndexService index){this.index=index;}
  public List<SearchResultDTO> search(String q,Long owner) throws Exception {
    q=q.trim();
    if(q.isEmpty()||q.length()>200) throw new IllegalArgumentException("Enter 1 to 200 characters");
    boolean phrase=q.length()>2&&q.startsWith("\"")&&q.endsWith("\"");
    String safe=QueryParser.escape(phrase?q.substring(1,q.length()-1):q.toLowerCase());
    Query query=new QueryParser("text",index.analyzer()).parse(phrase?"\""+safe+"\"":safe);
    try(DirectoryReader reader=DirectoryReader.open(index.directory())){
      IndexSearcher searcher=new IndexSearcher(reader);
      searcher.setSimilarity(new BM25Similarity(1.2f,0.75f));
      Highlighter h=new Highlighter(new SimpleHTMLFormatter("<mark>","</mark>"),new SimpleHTMLEncoder(),new QueryScorer(query));
      List<SearchResultDTO> results=new ArrayList<>();
      for(ScoreDoc hit:searcher.search(new BooleanQuery.Builder().add(query,BooleanClause.Occur.MUST)
          .add(new TermQuery(new org.apache.lucene.index.Term("owner",owner.toString())),BooleanClause.Occur.FILTER).build(),10).scoreDocs){ // already sorted by score
        var d=searcher.storedFields().document(hit.doc);
        String snippet=h.getBestFragment(index.analyzer(),"text",d.get("text"));
        results.add(new SearchResultDTO(Long.valueOf(d.get("id")),d.get("fileName"),snippet==null?"":snippet,hit.score));
      }
      return results;
    }
  }
}
