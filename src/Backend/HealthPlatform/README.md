# 后端服务

项目结构 以pom文件管理多个微服务

- HealthPlatform-all
  - dependencies 管理所有组件依赖 环境依赖
  - framework 管理所有公用组件
  - services 管理所有的微服务
    - user-service 用户服务
    - file-service 文件服务

## 一、基础服务配置
## **1.mysql**
详情请见：[MySQL详细配置](doc/MySQL.md)

## **2.redis**

### 2.1 配置
- 修改绑定地址，将 `bind 127.0.0.1 -::1` 注释掉或改为 `bind 0.0.0.0` 允许远程连接
- 关闭保护模式，允许远程连接 `protected-mode no`
- 设置访问密码（强烈建议设置一个强密码）`requirepass root123`
- 启用 AOF 持久化（或 RDB，或两者都启用）`appendonly yes`
- 指定数据持久化目录（容器内的路径，与后续挂载卷对应） `dir /data`
- 非后台运行，Docker 容器需要前台运行 `daemonize no`

### 2.2 部署

测试版
```docker
sudo docker run --name hp_redis \
-p 6379:6379 \
-v /home/dhl/health_platform/redis:/data \
-v /home/dhl/health_platform/redis_config/redis.conf:/etc/redis/redis.conf \
-d \
--restart unless-stopped \
redis \
redis-server /etc/redis/redis.conf
```
正式版
```docker
docker run --name hp_redis \
-p 26379:6379 \
-v /home/new_home/daihl/work/data/redis:/data \
-v /home/new_home/daihl/work/data/redis_config/redis.conf:/etc/redis/redis.conf \
-d \
--restart unless-stopped \
redis \
redis-server /etc/redis/redis.conf
```

## **3.minio**

### 3.1 下载
官网
```
https://docs.min.io/enterprise/aistor-object-store/installation/container/install/
```
镜像拉取
```docker
docker pull quay.io/minio/aistor/minio
```
### 3.2 部署
```docker
docker run -dt                                             \
  -p 29000:9000 -p 29001:9001                                \
  -v /home/new_home/daihl/work/data/minio/data:/mnt/data                            \
  -v /home/new_home/daihl/work/data/minio/minio.license:/minio.license              \
  --name "hp_minio"                                   \
  quay.io/minio/aistor/minio:latest minio server /mnt/data \
  --license /minio.license
```

## 二、公用模块设计

## **1.自定义异常抛出**

### 1.1 简介
为所有服务自定义了三类异常
- ClientException   客户端异常
- ServiceException  服务端异常
- RemoteException   远程服务异常

为所有异常添加了异常状态码与简介
详见 `framework.error` 下的 `errorcode` 中的 `BaseErrorCode`

## **2.Token的生成与认证**
提供了最基础的额token生成与校验任务
- Token生成 基于用户ID生成一个校验时间非常长的token
- Token校验 返回bool值类型

详见 `framework.JwtTokenManager` 下的 `JWTUtil`

## 三、后端服务

## **1.用户服务**

### 1.1 简介
用户服务包含的基础功能：
- 增：用户注册服务
- 删：用户注销服务
- 改：用户信息修改
- 查：用户信息查询
- 登录：用户登录服务

用户服务的官方环境依赖：

用户服务的自定义公共组件依赖：

### 1.2 流程设计
#### 1.2.1 用户注册流程
![用户注册流程](doc/pngs/用户注册流程.png)
#### 1.2.2 用户登录流程
![用户登录流程](doc/pngs/用户登录流程.png)
#### 1.3 api 接口 与 测试用例
- 注册：用户注册服务 `/api/user-service/v1/register`

请求体结构：
```json
{
    "username":"dhlddd",
    "password":"dhlddd",
    "phone":"12345678918",
    "mail":"12363@qq.com"
}
```

返回体结构：
```json
{
    "code": "0",
    "message": null,
    "data": {
        "username": "dhlddd",
        "phone": "12345678918",
        "mail": "12363@qq.com"
    },
    "requestId": null,
    "success": true
}
```
- 登录：用户登录服务 `/api/user-service/v1/login`

请求体结构：
```json
{
    "username":"dhlddd",
    "password":"dhlddd"
}
```

返回体结构：
```json
{
    "code": "0",
    "message": null,
    "data": {
        "userId": "1000000000",
        "username": "dhlddd",
        "accessToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxMDAwMDAwMDAwIiwidXNlcm5hbWUiOiJkaGxkZGQiLCJpYXQiOjE3NzEwNzkwODksImV4cCI6MTc3MTA4MjY4OX0.HVFj_6elnXC5rdzk3vF5sPQZhoS9_9vtcDOUD-Ycp4DsYb7YUzn3-veDJuTuMhp7_-Al4tj1vkQ5gEzK3MLUgg"
    },
    "requestId": null,
    "success": true
}
```
#### 1.4 部署
```docker
sudo docker run -p 28081:8081 -d --network hp_net --name hp_us --restart unless-stopped hp_us
```

### **2.文件服务**

#### 2.1 简介
- 文件 增：文件的上传
- 文件 删：文件的删除
- 文件 改：文件信息的修改
- 文件 查：文件详情的全量查询、分页查询
- 文件 下载：获取文件的Minio下载链接
#### 2.2 流程设计

#### 2.2.1 文件上传流程
![文件上传服务](doc/pngs/文件上传服务.png)

#### 2.2.2 文件全量查询流程
![文件全量查询](doc/pngs/全量文件查询.png)

#### 2.2.3 文件分页查询流程
![文件分页查询](doc/pngs/文件分页查询流程.png)

#### 2.2.4 获取文件下载路由的流程
![获取文件下载路由](doc/pngs/获取文件下载路由.png)

#### 2.2.5 文件删除的流程
![文件删除流程](doc/pngs/文件删除流程.png)

#### 2.3 api 接口 与 测试用例
- 上传：上传文件 `/api/file-service/v1/file/upload`

请求体结构：
![文件上传测试截图](doc/pngs/文件上传测试截图.png)

返回体结构：
```json
[
    {
        "success": true,
        "message": "文件上传成功",
        "fileId": 1
    }
]
```

- 查询（全量查询）：查询上传文件的所有信息 `/api/file-service/v1/file/query`

请求体结构：
```json
{
    "fileId": 1,
    "userId": null,
    "taskId": null
}
```

返回体结构：
```json
{
    "fileDOList": [
        {
            "fileId": 1,
            "userId": 1000000000,
            "taskId": null,
            "filePath": "1000000000/files/文件删除流程_20260227173738_4e192e475b1e40daa236a4bafba256ef.png",
            "fileSize": 40665,
            "hashValue": "",
            "modelName": null,
            "isComplete": 0,
            "resultDetails": null,
            "createTime": "2026-02-27T09:37:38.000+00:00",
            "updateTime": "2026-02-27T09:37:38.000+00:00",
            "delFlag": 0
        }
    ]
}
```

- 查询（分页查询）：查询上传文件的所有信息 `/api/file-service/v1/file/page/query`

请求体结构：
```json
{
    "fileId":1,
    "userId":null,
    "taskId":null,
    "pageNum": 1,
    "pageSize": 10
}
```

返回体结构：
```json
{
    "records": [
        {
            "fileId": 1,
            "userId": 1000000000,
            "taskId": null,
            "filePath": "1000000000/files/文件删除流程_20260227173738_4e192e475b1e40daa236a4bafba256ef.png",
            "fileSize": 40665,
            "hashValue": "",
            "modelName": null,
            "isComplete": 0,
            "resultDetails": null,
            "createTime": "2026-02-27T09:37:38.000+00:00",
            "updateTime": "2026-02-27T09:37:38.000+00:00",
            "delFlag": 0
        }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "orders": [],
    "optimizeCountSql": true,
    "searchCount": true,
    "maxLimit": null,
    "countId": null,
    "pages": 1
}
```

- 删除：删除文件 `/api/file-service/v1/file/delete`

请求体结构：
```json
{
    "fileId":1
}
```

返回体结构：
```json
{
    "success": true,
    "message": "删除成功"
}
```

- 下载：下载文件 `/api/file-service/v1/file/download`

请求体结构：
```json
{
    "fileId":1
}
```

返回体结构：
```json
{
    "success": true,
    "message": "获取下载链接成功",
    "downloadUrl": "http://121.43.63.191:29000/health-platform-minio-test/1000000000/files/文件删除流程_20260227173738_4e192e475b1e40daa236a4bafba256ef.png"
}
```

#### 2.4 部署
```docker
docker run -d -p 28082:8082 --name hp_fs --network hp_net --restart unless-stopped  hp_fs
```

### **3.任务服务**

#### 3.1 简介
- 任务 增：任务的创建
- 任务 删：任务的删除
- 任务 改：任务的修改
- 任务 查：任务详情的查询 包含全量查询和分页查询
#### 3.2 流程设计

#### 3.2.1 任务创建流程
![任务创建流程](doc/pngs/任务创建流程.png)

#### 3.2.2 任务删除流程
![任务删除流程](doc/pngs/任务删除流程.png)

#### 3.2.3 任务查询流程 全量查询
![任务查询流程](doc/pngs/任务全量查询流程.png)

#### 3.2.4 任务查询流程 分页查询
![任务分页流程](doc/pngs/任务分页查询流程.png)

#### 3.3 api 接口 与 测试用例

- 创建：任务的创建 `/api/file-service/v1/task/create`

请求体结构：
```json
{
  "userId": 1000000000,
  "taskName": "测试任务001",
  "taskType": "分割任务001",
  "modelName": "nnUNet",
  "fileIds": [
    2
  ]
}
```

返回体结构：
```json
{
  "success": true,
  "message": "任务创建成功",
  "taskId": 2
}
```

- 创建：任务的删除 `/api/file-service/v1/task/delete`

请求体结构：
```json
{
  "taskId": 1
}
```

返回体结构：
```json
{
  "success": true,
  "message": "任务删除成功"
}
```

- 查询 全量查询：任务的详细内容查询 `/api/file-service/v1/task/query`

请求体结构：
```json
{
  "taskId":2,
  "userId":null
}
```

```json
{
  "taskId": null,
  "userId": 1000000000
}
```

返回体结构：
```json
{
  "taskDOList": [
    {
      "taskId": 2,
      "userId": 1000000000,
      "taskName": "测试任务001",
      "taskType": "分割任务001",
      "taskNum": 1,
      "isComplete": 0,
      "createTime": "2026-02-27T13:19:26.000+00:00",
      "updateTime": "2026-02-27T13:19:26.000+00:00",
      "delFlag": 0
    }
  ]
}
```

```json
{
  "taskDOList": [
    {
      "taskId": 1,
      "userId": 1000000000,
      "taskName": "测试任务001",
      "taskType": "分割任务001",
      "taskNum": 1,
      "isComplete": 0,
      "createTime": "2026-02-27T13:16:30.000+00:00",
      "updateTime": "2026-02-27T13:16:30.000+00:00",
      "delFlag": 0
    },
    {
      "taskId": 2,
      "userId": 1000000000,
      "taskName": "测试任务001",
      "taskType": "分割任务001",
      "taskNum": 1,
      "isComplete": 0,
      "createTime": "2026-02-27T13:19:26.000+00:00",
      "updateTime": "2026-02-27T13:19:26.000+00:00",
      "delFlag": 0
    }
  ]
}
```

- 查询 分页查询：任务的详细内容查询 `/api/file-service/v1/task/page/query`

请求体结构：
```json
{
  "taskId": null,
  "userId": 1000000000,
  "pageNum": 1,
  "pageSize": 10
}
```

```json
{
  "taskId": 2,
  "userId": null,
  "pageNum": 1,
  "pageSize": 10
}
```

返回体结构：
```json
{
  "records": [
    {
      "taskId": 1,
      "userId": 1000000000,
      "taskName": "测试任务001",
      "taskType": "分割任务001",
      "taskNum": 1,
      "isComplete": 0,
      "createTime": "2026-02-27T13:16:30.000+00:00",
      "updateTime": "2026-02-27T13:16:30.000+00:00",
      "delFlag": 0
    },
    {
      "taskId": 2,
      "userId": 1000000000,
      "taskName": "测试任务001",
      "taskType": "分割任务001",
      "taskNum": 1,
      "isComplete": 0,
      "createTime": "2026-02-27T13:19:26.000+00:00",
      "updateTime": "2026-02-27T13:19:26.000+00:00",
      "delFlag": 0
    }
  ],
  "total": 2,
  "size": 10,
  "current": 1,
  "orders": [],
  "optimizeCountSql": true,
  "searchCount": true,
  "maxLimit": null,
  "countId": null,
  "pages": 1
}
```

```json
{
  "records": [
    {
      "taskId": 2,
      "userId": 1000000000,
      "taskName": "测试任务001",
      "taskType": "分割任务001",
      "taskNum": 1,
      "isComplete": 0,
      "createTime": "2026-02-27T13:19:26.000+00:00",
      "updateTime": "2026-02-27T13:19:26.000+00:00",
      "delFlag": 0
    }
  ],
  "total": 1,
  "size": 10,
  "current": 1,
  "orders": [],
  "optimizeCountSql": true,
  "searchCount": true,
  "maxLimit": null,
  "countId": null,
  "pages": 1
}
```
#### 3.4 部署