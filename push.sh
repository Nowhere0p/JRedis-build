#!/bin/sh

#PUSH TO MY OWN REPO ON GITHUB `NOWHERE`
git push nowhere
git checkout main
git merge master
git add ./
git commit -m 'synced'
git push nowhere
git checkout master
echo "synced with codecrafters"