# Surgical Waiting List – OpenMRS module

Built for **OpenMRS 2.1.1** (the Bahmni server) and **Java 8**.

## Layout

| Folder | What goes there |
| --- | --- |
| `api/src/main/java/.../surgicalwaitinglist/` | Activator, and later entities, services, DAOs (`api/` package) |
| `omod/src/main/java/.../web/controller/` | REST endpoints for the React microfrontend |
| `omod/src/main/resources/config.xml` | Module definition and privileges |
| `omod/src/main/resources/liquibase.xml` | Database tables (changeSets) |
| `omod/src/main/resources/moduleApplicationContext.xml` | Spring wiring for services |

## Build

```
cd ~/projects/openmrs-module-surgicalwaitinglist
mvn clean package
```
Result: `omod/target/surgicalwaitinglist-1.0.0-SNAPSHOT.omod`

## Deploy to the Vagrant Bahmni

```
# 1. copy the .omod into the folder that has the Vagrantfile (it is shared into the VM as /vagrant)
cp ~/projects/openmrs-module-surgicalwaitinglist/omod/target/surgicalwaitinglist-1.0.0-SNAPSHOT.omod <vagrant-folder>/
cd <vagrant-folder>
vagrant ssh
# 2. inside the VM
sudo cp /vagrant/surgicalwaitinglist-1.0.0-SNAPSHOT.omod /opt/openmrs/modules/
sudo chown bahmni:bahmni /opt/openmrs/modules/surgicalwaitinglist-1.0.0-SNAPSHOT.omod
sudo service openmrs restart
sudo tail -f /var/log/openmrs/openmrs.log
```
Check: Admin > Manage Modules lists "Surgical Waiting List", and
`https://192.168.10.6/openmrs/ws/rest/v1/surgicalwaitinglist/ping` returns `{"module":"surgicalwaitinglist","status":"running"}`.
