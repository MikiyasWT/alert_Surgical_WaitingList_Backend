#!/usr/bin/env bash
# Build the module, copy it into the Bahmni VM, restart OpenMRS, and follow the log.
# Stop the log with Ctrl+C. OpenMRS keeps running.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
VAGRANT_DIR="/home/kai/Documents/alert/bahmni-vagrant"
OMOD_NAME="surgicalwaitinglist-1.0.0-SNAPSHOT.omod"

cd "$ROOT"
echo "Building $OMOD_NAME"
mvn clean package -DskipTests

echo "Copying to $VAGRANT_DIR"
cp "omod/target/$OMOD_NAME" "$VAGRANT_DIR/"

cd "$VAGRANT_DIR"
echo "Installing on the VM and restarting OpenMRS"
echo "The log follows next. Press Ctrl+C once OpenMRS has started."
vagrant ssh -- -t "sudo cp /vagrant/$OMOD_NAME /opt/openmrs/modules/ && sudo chown bahmni:bahmni /opt/openmrs/modules/$OMOD_NAME && sudo service openmrs restart && sudo tail -f /var/log/openmrs/openmrs.log"
