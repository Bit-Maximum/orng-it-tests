#!/bin/bash
set -e

ALLURE_URL="${ALLURE_URL}"
ALLURE_PROJECT_ID="${ALLURE_PROJECT_ID}"
ALLURE_RESULTS_DIR="${ALLURE_RESULTS_DIR}"
BATCH_SIZE="${BATCH_SIZE:-30}"

echo "Cleaning old results on server..."
curl -X GET "$ALLURE_URL/api/allure-docker-service/clean-results?project_id=$ALLURE_PROJECT_ID&generate_report=false"

echo "Sending results to Allure Docker Service..."

batch_num=0
file_count=0
first=true
echo '{"results": [' > payload.json

for file in "$ALLURE_RESULTS_DIR"/*; do
  [ -f "$file" ] || continue
  filename=$(basename "$file")
  [ "$filename" = "payload.json" ] && continue

  content=$(base64 -w 0 "$file")

  if [ "$first" = true ]; then
    echo "{\"file_name\":\"$filename\",\"content_base64\":\"$content\"}" >> payload.json
    first=false
  else
    echo ",{\"file_name\":\"$filename\",\"content_base64\":\"$content\"}" >> payload.json
  fi

  file_count=$((file_count + 1))

  if [ "$file_count" -ge "$BATCH_SIZE" ]; then
    echo "]}" >> payload.json
    batch_num=$((batch_num + 1))

    echo "Sending batch $batch_num ($file_count files)..."

    curl -X POST "$ALLURE_URL/api/allure-docker-service/send-results?project_id=$ALLURE_PROJECT_ID&force_project_creation=true&generate_report=false" \
      -H "Content-Type: application/json" \
      -d @payload.json \
      -w "\nHTTP Status: %{http_code}\n"

    echo '{"results": [' > payload.json
    first=true
    file_count=0
  fi
done

if [ "$file_count" -gt 0 ]; then
  echo "]}" >> payload.json
  batch_num=$((batch_num + 1))

  echo "Sending final batch $batch_num ($file_count files)..."

  curl -X POST "$ALLURE_URL/api/allure-docker-service/send-results?project_id=$ALLURE_PROJECT_ID&force_project_creation=true&generate_report=false" \
    -H "Content-Type: application/json" \
    -d @payload.json \
    -w "\nHTTP Status: %{http_code}\n"
fi

echo "Generating report..."
curl -s -X GET "$ALLURE_URL/api/allure-docker-service/generate-report?project_id=$ALLURE_PROJECT_ID" \
  -w "\nHTTP Status: %{http_code}\n"

echo "Total batches sent: $batch_num"
rm -f payload.json