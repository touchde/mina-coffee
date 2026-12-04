# Mina Coffee: Mobile DevOps

The real product of the Mobile DevOps book: a GraphQL server for Mina Coffee's menu and orders, and the apps that use it. Every pipeline in the book runs here on GitHub Actions.

| Folder          | What it is                                         | Status                 |
| --------------- | -------------------------------------------------- | ---------------------- |
| `server/`       | The GraphQL API: menu, orders, prices (Node.js)    | Coming in lesson 1     |
| `android/`      | The Android app (Kotlin, Jetpack Compose)          | Here (first CI test)   |
| `ios/`          | The iOS app (Swift, SwiftUI)                       | Coming in lesson 4     |
| `flutter/`      | The Flutter app (Dart)                             | Coming in lesson 4     |
| `react-native/` | The React Native app (TypeScript, Expo)            | Coming in lesson 4     |
| `.github/`      | The workflows that build, test, sign, and ship     | Grows with each lesson |

Each lesson of the book starts from a tag: `git checkout lesson-1`, `lesson-2`, and so on.

Prices are in riel: latte 6000, mocha 6500, Americano 5000, green tea 4500, croissant 4000. Members get 20% off, then 10% tax.
