-- create-users.sql
--
-- Copyright (c) 2012-2025 Rafael Corchuelo.
--
-- In keeping with the traditional purpose of furthering education and research, it is
-- the policy of the copyright owner to permit non-commercial use and redistribution of
-- this software. It has been tested carefully, but it is not guaranteed for any particular
-- purposes. The copyright owner does not offer any warranties or representations, nor do
-- they accept any liabilities with respect to them.

-- HINT: replace "username" and "password" by a proper username and password, respectively.
-- HINT+ Note that you mustn't create a "root" or a "acme-user" user, since these users
-- HINT+ are created during the setup process.

drop user if exists 'username'@'%';
create user 'acme-user'@'%' identified by 'password';
revoke all privileges, grant option from 'username'@'%';
