#!/usr/bin/env bash
# Ispisuje početnu lozinku administratora (postoji samo do prve prijave)
docker exec nexus cat /nexus-data/admin.password && echo
