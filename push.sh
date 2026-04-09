#!/bin/sh

#PUSH TO MY OWN REPO ON GITHUB `NOWHERE`
git checkout main
git merge main
git add ./
git commit -m 'synced'
git push nowhere
git checkout master
echo "synced with codecrafters"