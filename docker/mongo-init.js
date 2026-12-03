db.getSiblingDB('school_materials').createUser({
  user: 'school',
  pwd: process.env.MONGO_APP_PASSWORD,
  roles: [{ role: 'readWrite', db: 'school_materials' }],
});
