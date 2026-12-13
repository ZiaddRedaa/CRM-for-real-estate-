IF DB_ID(N'AuthDB') IS NULL CREATE DATABASE [AuthDB];
IF DB_ID(N'ClientDB') IS NULL CREATE DATABASE [ClientDB];
IF DB_ID(N'property_db') IS NULL CREATE DATABASE [property_db];
IF DB_ID(N'deal_db') IS NULL CREATE DATABASE [deal_db];
IF DB_ID(N'interaction_db') IS NULL CREATE DATABASE [interaction_db];
GO

IF SUSER_ID(N'crm_app') IS NULL
    CREATE LOGIN [crm_app] WITH PASSWORD = '$(CRM_DB_PASSWORD)';
GO

USE [AuthDB];
IF USER_ID(N'crm_app') IS NULL CREATE USER [crm_app] FOR LOGIN [crm_app];
IF IS_ROLEMEMBER(N'db_owner', N'crm_app') = 0 ALTER ROLE [db_owner] ADD MEMBER [crm_app];
GO

USE [ClientDB];
IF USER_ID(N'crm_app') IS NULL CREATE USER [crm_app] FOR LOGIN [crm_app];
IF IS_ROLEMEMBER(N'db_owner', N'crm_app') = 0 ALTER ROLE [db_owner] ADD MEMBER [crm_app];
GO

USE [property_db];
IF USER_ID(N'crm_app') IS NULL CREATE USER [crm_app] FOR LOGIN [crm_app];
IF IS_ROLEMEMBER(N'db_owner', N'crm_app') = 0 ALTER ROLE [db_owner] ADD MEMBER [crm_app];
GO

USE [deal_db];
IF USER_ID(N'crm_app') IS NULL CREATE USER [crm_app] FOR LOGIN [crm_app];
IF IS_ROLEMEMBER(N'db_owner', N'crm_app') = 0 ALTER ROLE [db_owner] ADD MEMBER [crm_app];
GO

USE [interaction_db];
IF USER_ID(N'crm_app') IS NULL CREATE USER [crm_app] FOR LOGIN [crm_app];
IF IS_ROLEMEMBER(N'db_owner', N'crm_app') = 0 ALTER ROLE [db_owner] ADD MEMBER [crm_app];
GO

