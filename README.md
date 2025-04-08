# 13th_group 项目

这是一个前后端分离的Web应用项目。

## 项目结构

- `backend/` - Spring Boot后端项目
- `frontend/` - Vue.js前端项目

## 后端部分

### 代码框架

以下是后端代码结构：  

- src/
    - main/
        - java/
            - com.example.springboot101/
                - config/（配置类）
                    - KaptchaConfig
                    - SecurityConfig
                    - WebSecurityConfig
                    - CorsConfig
                - controller/（定义接口，处理HTTP请求和响应）
                    - AuthController
                    - CaptchaController
                    - Response
                - entity/（定义数据模型，对应数据库中的表结构）
                    - User
                - exception/（自定义异常和全局异常处理器，统一处理业务逻辑中的错误）
                    - CaptchaincorrectException
                    - GlobalExceptionHandler
                    - InvalidPasswordException
                    - InvalidUsernameException
                    - UserNotFoundException
                    - UsernameAlreadyExistsException
                - repository/（数据访问层，负责与数据库交互）
                    - UserRepository
                - service/（业务逻辑层，处理核心业务规则）
                    - impl/
                        - UserServiceImpl
                    - UserService
                - util/（存放工具类）
                    - JWTUtil
                - Springboot101Application 

## 前端部分

以下为前端代码结构：

- src/
    - assets/
        - css/
            - style.css
    - components/
        - 各种Vue组件
    - views/
        - Home.vue
        - Login.vue
        - Register.vue
    - router/
        - index.js
    - App.vue
    - main.js

## 开发指南

### 后端开发

```bash
cd backend
./mvnw spring-boot:run
```