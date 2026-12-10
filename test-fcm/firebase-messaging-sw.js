importScripts('https://www.gstatic.com/firebasejs/10.14.1/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/10.14.1/firebase-messaging-compat.js');

firebase.initializeApp({
    apiKey: "AIzaSyDl2b_v9GoQDaxcXD-r6OXGaJvjerst9Zo",      
    authDomain: "santeplus-tp-e0f8e.firebaseapp.com",  projectId: 'XXXX',
    storageBucket: "santeplus-tp-e0f8e.firebasestorage.app",  messagingSenderId: 'XXXX',
    appId: "1:445535549486:web:afdcd014dde7ebc53f87bf"
});

firebase.messaging();