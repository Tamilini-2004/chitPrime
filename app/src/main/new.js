service cloud.firestore {
  match /databases/{database}/documents {
    // Check if the requesting user is an admin
    function isAdmin() {
      return get(/databases/$(database)/documents/users/$(request.auth.uid)).data.isAdmin == true;
    }

    match /users/{userId} {
      allow read, write: if request.auth.uid == userId || isAdmin();
    }
    
    match /groups/{groupId} {
      allow read: if request.auth != null;
      allow write: if isAdmin();
    }
  }
}