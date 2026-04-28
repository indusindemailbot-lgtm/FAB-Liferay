create table RNR_Nomination (
	nominationId LONG not null primary key,
	eventName VARCHAR(75) null,
	nomineeEmployeeId VARCHAR(75) null,
	nomineeName VARCHAR(75) null,
	nomineeDesignation VARCHAR(75) null,
	nominatorUserId LONG,
	nominatorScreenName VARCHAR(75) null,
	nominationType VARCHAR(75) null,
	message VARCHAR(75) null,
	photoUuid VARCHAR(75) null,
	createDate DATE null,
	modifiedDate DATE null
);