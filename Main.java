package com.company;

import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.TextField;

import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.queryparser.classic.ParseException;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.IndexSearcher;

import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import java.io.IOException;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) throws IOException, ParseException {
        Directory dir = FSDirectory.open(Paths.get("index"));
        try (IndexWriter writer = new IndexWriter(dir, new IndexWriterConfig(new StandardAnalyzer()))) {

            Document doc = new Document();
            doc.add(new TextField("title", "Hello, World!", Field.Store.YES));
            doc.add(new TextField("content", "This is a sample document.", Field.Store.YES));
            Document newdoc = new Document();
            newdoc.add(new TextField("title","random doc",Field.Store.YES));
            newdoc.add(new TextField("content","sample lucene",Field.Store.YES));

            writer.addDocument(doc);
            writer.addDocument(newdoc);
        }

        QueryParser parser = new QueryParser("content", new StandardAnalyzer());
        Query query = parser.parse("sample document");
        try (IndexReader reader = DirectoryReader.open(dir)) {

            IndexSearcher searcher = new IndexSearcher(reader);

            TopDocs results = searcher.search(query, 2);

            for (ScoreDoc scoreDoc : results.scoreDocs) {
                Document doc = searcher.doc(scoreDoc.doc);
                System.out.println(doc.get("title"));
                System.out.println(doc.get("content"));
            }
        }

    }
}
