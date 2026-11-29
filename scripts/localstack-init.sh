#!/bin/sh
set -e
awslocal s3 mb s3://reservas-eventos-local || true
