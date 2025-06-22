#!/bin/sh
set -e
# echo "Czekam aż Minio będzie gotowe..."
# until curl -s http://minio1:9000/minio/health/ready; do
#   sleep 3
# done
sleep 10  # poczekaj jeszcze chwilę po healthchecku dla pewności

if [ "$PROD" = "true" ]; then
  mc alias set local http://minio-karierownik:9000 admin AhlEBUngoRoP
else
  mc alias set local http://minio1:9000/ admin admin123
fi

echo "Tworzę bucket 'technology'..."
mc mb -p local/technology || echo "Bucket 'technology' już istnieje"

mc mb -p local/company || echo "Bucket 'company' już istnieje"

mc mb -p local/applications || echo "Bucket 'applications' już istnieje"

mc anonymous set download local/technology

mc anonymous set download local/company

echo "Bucket i dostęp gotowe."