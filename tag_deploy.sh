#!/bin/bash
branch=$(git branch | sed -n -e 's/^\* \(.*\)/\1/p')
if [ "$1" = "fynd" ] || [ "$1" = "jioecomm" ] || [ "$1" = "jioretailer" ] || [ "$1" = "erase" ] || [ "$1" = "frolic" ] || [ "$1" = "jio" ]; then
  branch=$(git branch | sed -n -e 's/^\* \(.*\)/\1/p')
  if [ "$branch" = "master" ]; then
    TAG=deploy.$1
    echo "Deploying $TAG $branch"
    git tag $TAG -f
    git push origin $TAG -f
  else
    echo "Error: Deploying prod from $branch"
  fi
else
  if [ $1 = "jmpz0" ]; then
    COMMIT_MSG="ID:JMP-2992 <Branch: $branch> SIT Deployment Tag"
  else
    COMMIT_MSG="ID:JMP-3942 <Branch: $branch> UAT Deployment Tag"
  fi
  PREVIOUS_COMMIT_MSG=$(git log -1 --pretty=%B)
  if [[ "$PREVIOUS_COMMIT_MSG" != *"$COMMIT_MSG"* ]]; then
    git commit --allow-empty -m "$COMMIT_MSG"
  fi
  TAG="deploy.$1.$(date +%s)"
  echo "Deploying $TAG $branch"
  git tag $TAG
  git push origin $TAG
fi
