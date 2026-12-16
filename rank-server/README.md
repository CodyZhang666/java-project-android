# 云排行榜

在仓库根目录运行 `./gradlew :rank-server:run`。Windows 可用 `gradlew.bat :rank-server:run`。服务监听 TCP 8080，成绩保存在服务端工作目录的 `cloud-ranks.db`。可用 `--args="8081 ranks.db"` 修改端口和数据库文件路径。

- 模拟器使用默认地址 `http://10.0.2.2:8080`。真机与服务器应处于同一局域网，在主菜单的云排行榜里将地址改为服务器电脑的局域网 IP 和端口。
- 游戏结算页使用「上传云榜」同步这一局成绩，使用「保存并查看排行」保存到手机本地。多人对战结算也可以上传。
- 云榜按难度查询前 20 名。分数相同时，先完成的记录排在前面。对同一局的重复上传通过对局 ID 去重。

`POST /api/ranks` 接收 `id`（对局 UUID）、`difficulty`（`EASY`、`NORMAL`、`HARD`）、`name`、`score` 和 `time`（毫秒时间戳）。`GET /api/ranks?difficulty=EASY` 返回按分数降序排列的 JSON 数组。

服务用于课程联调，采用客户端上报分数。部署到公网时，客户端支持填写带 HTTPS 的服务器地址。
