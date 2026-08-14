create role itda with
    login
    superuser
    inherit
    createdb
    nocreaterole
    noreplication
    PASSWORD 'accuver1234!';


create tablespace itda
    owner itda
    location '/pg_itda_data';
    -- location 'D:\Projects\ATAS\Local\DB\Tablespace';
    -- linux의 경우 이 경로를 사용하자
    -- wiki의 '프로젝트 배포 서버 최초 설정'을 먼저 진행하고 사용하도록 한다.

create database itda
    with
    owner = itda
    encoding = 'UTF8'
    tablespace = itda;