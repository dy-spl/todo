# Todo管理アプリ

## アプリ概要

JavaとSpring Bootを使用して開発したTodo管理アプリです。

ユーザー登録・ログイン機能を備えており、ログインしたユーザーごとにTodoを管理できます。

## 使用技術

| 分類 | 技術 |
|---|---|
| 言語 | Java 17（pom.xmlの設定） |
| フレームワーク | Spring Boot 4.2.0 |
| データベース | PostgreSQL |
| ORM | Spring Data JPA |
| テンプレートエンジン | Thymeleaf |
| セキュリティ | Spring Security |
| テスト | JUnit 5、Mockito、MockMvc |
| テスト用DB | H2 |
| 開発環境 | Eclipse |

## 主な機能

### ユーザー機能
- ユーザー登録
- ログイン・ログアウト
- パスワードのハッシュ化

### Todo管理機能
- Todoの一覧表示
- Todoの新規登録
- Todoの編集
- Todoの削除（論理削除）
- Todoの完了・未完了の切り替え
- ログインユーザーごとのTodo管理

### セキュリティ機能
- 未ログインユーザーのアクセス制限
- ユーザー認証
- BCryptによるパスワードのハッシュ化

## テスト

JUnit 5、Mockito、MockMvcを使用してテストを実施しています。

主なテスト対象：
- TodoRepository
- UserRepository
- TodoService
- UserService
- TodoController
- UserController
- SecurityConfig

テストはMavenを使用して実行し、全件成功を確認しています。

## 起動方法

1. JavaとPostgreSQLを準備する
2. PostgreSQLにTodoアプリ用のデータベースを作成する
3. データベースの接続情報を設定する
4. Mavenで依存関係を取得する
5. Spring Bootアプリケーションを起動する

## 開発目的

JavaとSpring Bootを使用したWebアプリケーションの開発学習を目的として制作しました。

ユーザー認証、データベース操作、アクセス制御、テストコードの作成などを実践しました。
