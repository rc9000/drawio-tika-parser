# Draw.io extraction with Tika Server

This runs Apache Tika Server from local jars and adds a custom parser for Draw.io XML.

The parser extracts only non-empty `value` attributes from `mxCell` elements. XML entities are decoded by SAX, and embedded Draw.io HTML fragments are converted to plain text with jsoup.

## Run

```sh
./run-tika-server.sh
```

The script:

1. Downloads `org.apache.tika:tika-server-standard:3.2.3` into `lib/` if missing.
2. Builds `target/drawio-tika-parser-1.0.0.jar`.
3. Starts Tika Server on `http://127.0.0.1:9998`.

## Test the samples

```sh
./extract-samples.sh
```

For direct calls, either set the Draw.io MIME type:

```sh
curl -sS -X PUT \
  -H 'Content-Type: application/vnd.jgraph.mxfile' \
  -H 'Accept: text/plain' \
  --data-binary @sample1.drawio \
  http://127.0.0.1:9998/tika
```

or leave the content type unset so the bundled `DrawioDetector` can identify the XML:

```sh
curl -sS -X PUT \
  -H 'Content-Type:' \
  -H 'Accept: text/plain' \
  --data-binary @sample1.drawio \
  http://127.0.0.1:9998/tika
```
# drawio-tika-parser
