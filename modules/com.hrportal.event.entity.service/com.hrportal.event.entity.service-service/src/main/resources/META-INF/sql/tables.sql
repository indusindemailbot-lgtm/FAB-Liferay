create table Events (
	eventId LONG not null primary key,
	name VARCHAR(75) null,
	description VARCHAR(75) null,
	startDate DATE null,
	endDate DATE null,
	active_ BOOLEAN,
	createDate DATE null,
	modifiedDate DATE null
);