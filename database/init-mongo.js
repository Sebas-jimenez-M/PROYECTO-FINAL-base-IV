// Script de inicialización de MongoDB para NexusGames Store
// Base de datos objetivo: nexusgames_db

db = db.getSiblingDB('nexusgames_db');

// 1. Limpiar colecciones previas si existen y crearlas explícitamente
db.videojuegos.drop();
db.clientes.drop();
db.pedidos.drop();

db.createCollection('videojuegos');
db.createCollection('clientes');
db.createCollection('pedidos');

// 2. Creación de índices especificados en el Plan de Trabajo
// Colección: videojuegos
db.videojuegos.createIndex(
    { codigoSku: 1 },
    { unique: true, name: 'idx_videojuegos_codigo_sku_unique' }
);
db.videojuegos.createIndex(
    { genero: 1, plataforma: 1, precio: 1 },
    { name: 'idx_videojuegos_genero_plataforma_precio' }
);
db.videojuegos.createIndex(
    { titulo: 'text', desarrollador: 'text' },
    { name: 'idx_videojuegos_texto_titulo_desarrollador' }
);

// Colección: clientes
db.clientes.createIndex(
    { email: 1 },
    { unique: true, name: 'idx_clientes_email_unique' }
);

// Colección: pedidos
db.pedidos.createIndex(
    { fechaPedido: -1, estado: 1 },
    { name: 'idx_pedidos_fecha_estado' }
);

// 3. Catálogo de 29 videojuegos realistas
const videojuegosData = [
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-001',
        titulo: 'Elden Ring: Shadow of the Erdtree Edition',
        genero: 'RPG',
        plataforma: 'PS5',
        desarrollador: 'FromSoftware',
        anioLanzamiento: 2024,
        precio: 69.99,
        stock: 25,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/EldenRingShadowoftheErdtreeEdition.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-SWI-002',
        titulo: 'The Legend of Zelda: Tears of the Kingdom',
        genero: 'Aventura',
        plataforma: 'Nintendo Switch',
        desarrollador: 'Nintendo EPD',
        anioLanzamiento: 2023,
        precio: 69.99,
        stock: 18,
        clasificacionEsrb: 'E10+',
        imagenUrl: '/assets/TheLegendofZeldaTearsoftheKingdom.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-003',
        titulo: 'God of War Ragnarok',
        genero: 'Acción',
        plataforma: 'PS5',
        desarrollador: 'Santa Monica Studio',
        anioLanzamiento: 2022,
        precio: 59.99,
        stock: 14,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/GodofWarRagnarok.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-004',
        titulo: 'Cyberpunk 2077: Ultimate Edition',
        genero: 'RPG',
        plataforma: 'PC',
        desarrollador: 'CD Projekt Red',
        anioLanzamiento: 2023,
        precio: 54.99,
        stock: 22,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/Cyberpunk2077UltimateEdition.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-XBX-005',
        titulo: 'Halo Infinite',
        genero: 'Shooter',
        plataforma: 'Xbox Series X',
        desarrollador: '343 Industries',
        anioLanzamiento: 2021,
        precio: 39.99,
        stock: 16,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/HaloInfinite.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-XBX-006',
        titulo: 'Forza Horizon 5',
        genero: 'Carreras',
        plataforma: 'Xbox Series X',
        desarrollador: 'Playground Games',
        anioLanzamiento: 2021,
        precio: 49.99,
        stock: 19,
        clasificacionEsrb: 'E',
        imagenUrl: '/assets/ForzaHorizon5.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-007',
        titulo: 'Baldurs Gate 3',
        genero: 'RPG',
        plataforma: 'PC',
        desarrollador: 'Larian Studios',
        anioLanzamiento: 2023,
        precio: 59.99,
        stock: 30,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/BaldursGate3.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-SWI-008',
        titulo: 'Super Mario Bros. Wonder',
        genero: 'Aventura',
        plataforma: 'Nintendo Switch',
        desarrollador: 'Nintendo EPD',
        anioLanzamiento: 2023,
        precio: 59.99,
        stock: 27,
        clasificacionEsrb: 'E',
        imagenUrl: '/assets/SuperMarioBrosWonder.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-009',
        titulo: 'Marvels Spider-Man 2',
        genero: 'Acción',
        plataforma: 'PS5',
        desarrollador: 'Insomniac Games',
        anioLanzamiento: 2023,
        precio: 69.99,
        stock: 4,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/MarvelsSpiderMan2.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-010',
        titulo: 'Hollow Knight',
        genero: 'Aventura',
        plataforma: 'PC',
        desarrollador: 'Team Cherry',
        anioLanzamiento: 2017,
        precio: 14.99,
        stock: 40,
        clasificacionEsrb: 'E10+',
        imagenUrl: '/assets/HollowKnight.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-011',
        titulo: 'Resident Evil 4 Remake',
        genero: 'Terror',
        plataforma: 'PS5',
        desarrollador: 'Capcom',
        anioLanzamiento: 2023,
        precio: 49.99,
        stock: 11,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/ResidentEvil4Remake.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-012',
        titulo: 'EA Sports FC 25',
        genero: 'Deportes',
        plataforma: 'PS5',
        desarrollador: 'EA Sports',
        anioLanzamiento: 2024,
        precio: 69.99,
        stock: 35,
        clasificacionEsrb: 'E',
        imagenUrl: '/assets/EASportsFC25.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-SWI-013',
        titulo: 'Mario Kart 8 Deluxe',
        genero: 'Carreras',
        plataforma: 'Nintendo Switch',
        desarrollador: 'Nintendo EPD',
        anioLanzamiento: 2017,
        precio: 59.99,
        stock: 3,
        clasificacionEsrb: 'E',
        imagenUrl: '/assets/MarioKart8Deluxe.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-014',
        titulo: 'Age of Empires IV',
        genero: 'Estrategia',
        plataforma: 'PC',
        desarrollador: 'Relic Entertainment',
        anioLanzamiento: 2021,
        precio: 39.99,
        stock: 15,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/AgeofEmpiresIV.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-XBX-015',
        titulo: 'Starfield',
        genero: 'RPG',
        plataforma: 'Xbox Series X',
        desarrollador: 'Bethesda Game Studios',
        anioLanzamiento: 2023,
        precio: 69.99,
        stock: 2,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/Starfield.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-016',
        titulo: 'DOOM Eternal',
        genero: 'Shooter',
        plataforma: 'PC',
        desarrollador: 'id Software',
        anioLanzamiento: 2020,
        precio: 29.99,
        stock: 21,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/DOOMEternal.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-SWI-017',
        titulo: 'Metroid Prime Remastered',
        genero: 'Acción',
        plataforma: 'Nintendo Switch',
        desarrollador: 'Retro Studios',
        anioLanzamiento: 2023,
        precio: 39.99,
        stock: 5,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/MetroidPrimeRemastered.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-018',
        titulo: 'Gran Turismo 7',
        genero: 'Carreras',
        plataforma: 'PS5',
        desarrollador: 'Polyphony Digital',
        anioLanzamiento: 2022,
        precio: 59.99,
        stock: 0,
        clasificacionEsrb: 'E',
        imagenUrl: '/assets/GranTurismo7.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-XBX-020',
        titulo: 'Alan Wake 2',
        genero: 'Terror',
        plataforma: 'Xbox Series X',
        desarrollador: 'Remedy Entertainment',
        anioLanzamiento: 2023,
        precio: 59.99,
        stock: 9,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/AlanWake2.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-021',
        titulo: 'BioShock Remastered',
        genero: 'Shooter',
        plataforma: 'PC',
        desarrollador: 'Irrational Games',
        anioLanzamiento: 2016,
        precio: 19.99,
        stock: 20,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/bioshok.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-022',
        titulo: 'Call of Duty: Black Ops III',
        genero: 'Shooter',
        plataforma: 'PC',
        desarrollador: 'Treyarch',
        anioLanzamiento: 2015,
        precio: 29.99,
        stock: 17,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/bo3.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-023',
        titulo: 'Bully: Scholarship Edition',
        genero: 'Aventura',
        plataforma: 'PC',
        desarrollador: 'Rockstar New England',
        anioLanzamiento: 2008,
        precio: 14.99,
        stock: 12,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/bu.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-024',
        titulo: 'Doki Doki Literature Club Plus!',
        genero: 'Aventura',
        plataforma: 'PC',
        desarrollador: 'Team Salvato',
        anioLanzamiento: 2021,
        precio: 14.99,
        stock: 23,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/ddlc.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-025',
        titulo: 'MOUSE: P.I. For Hire',
        genero: 'Shooter',
        plataforma: 'PC',
        desarrollador: 'Fumi Games',
        anioLanzamiento: 2026,
        precio: 29.99,
        stock: 14,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/mousedoom.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-026',
        titulo: 'Pragmata',
        genero: 'Acción',
        plataforma: 'PS5',
        desarrollador: 'Capcom',
        anioLanzamiento: 2026,
        precio: 59.99,
        stock: 10,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/prag.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-027',
        titulo: 'Red Dead Redemption',
        genero: 'Aventura',
        plataforma: 'PC',
        desarrollador: 'Rockstar San Diego',
        anioLanzamiento: 2010,
        precio: 49.99,
        stock: 16,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/rdr.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-028',
        titulo: 'Resident Evil 7: Biohazard',
        genero: 'Terror',
        plataforma: 'PC',
        desarrollador: 'Capcom',
        anioLanzamiento: 2017,
        precio: 19.99,
        stock: 13,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/re7.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PS5-029',
        titulo: 'Resident Evil Requiem',
        genero: 'Terror',
        plataforma: 'PS5',
        desarrollador: 'Capcom',
        anioLanzamiento: 2026,
        precio: 69.99,
        stock: 8,
        clasificacionEsrb: 'M',
        imagenUrl: '/assets/re9.jpg'
    },
    {
        _id: new ObjectId(),
        codigoSku: 'NG-PC-030',
        titulo: 'Far Far West',
        genero: 'Shooter',
        plataforma: 'PC',
        desarrollador: 'Evil Raptor',
        anioLanzamiento: 2026,
        precio: 24.99,
        stock: 18,
        clasificacionEsrb: 'T',
        imagenUrl: '/assets/imagenJuego.png'
    }
];

db.videojuegos.insertMany(videojuegosData);

// 4. Catálogo de 20 clientes gamers
const clientesData = [
    {
        _id: new ObjectId(),
        nombreCompleto: 'Carlos Eduardo Mendoza',
        email: 'carlos.mendoza@nexusmail.com',
        telefono: '4151023401',
        gamerTag: 'ShadowKnight99',
        ciudad: 'San Miguel de Allende',
        fechaRegistro: new Date('2025-01-15T10:30:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Valeria Sofía Ramírez',
        email: 'valeria.ramirez@nexusmail.com',
        telefono: '4421984512',
        gamerTag: 'ValkyriePixel',
        ciudad: 'Querétaro',
        fechaRegistro: new Date('2025-01-22T14:15:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Sebastián Jiménez Morales',
        email: 'sebas.jimenez@nexusmail.com',
        telefono: '4151127890',
        gamerTag: 'SebasProMX',
        ciudad: 'San Miguel de Allende',
        fechaRegistro: new Date('2025-02-03T09:00:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Fernanda Guadalupe Torres',
        email: 'fernanda.torres@nexusmail.com',
        telefono: '4772345611',
        gamerTag: 'FerNovaGG',
        ciudad: 'León',
        fechaRegistro: new Date('2025-02-14T16:45:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Diego Alejandro Herrera',
        email: 'diego.herrera@nexusmail.com',
        telefono: '4613456722',
        gamerTag: 'DiegoFPS',
        ciudad: 'Celaya',
        fechaRegistro: new Date('2025-03-01T11:20:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Camila Andrea López',
        email: 'camila.lopez@nexusmail.com',
        telefono: '5541239876',
        gamerTag: 'CamiZelda',
        ciudad: 'Ciudad de México',
        fechaRegistro: new Date('2025-03-12T18:10:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Mateo Nicolás Vargas',
        email: 'mateo.vargas@nexusmail.com',
        telefono: '3318765432',
        gamerTag: 'MateoSouls',
        ciudad: 'Guadalajara',
        fechaRegistro: new Date('2025-03-25T13:05:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Sofía Isabel Castillo',
        email: 'sofia.castillo@nexusmail.com',
        telefono: '8112340987',
        gamerTag: 'SofiQuest',
        ciudad: 'Monterrey',
        fechaRegistro: new Date('2025-04-04T15:50:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Emiliano Cruz Navarro',
        email: 'emiliano.cruz@nexusmail.com',
        telefono: '4731098765',
        gamerTag: 'EmiStrategy',
        ciudad: 'Guanajuato',
        fechaRegistro: new Date('2025-04-18T12:00:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Renata Paola Ortega',
        email: 'renata.ortega@nexusmail.com',
        telefono: '2224567891',
        gamerTag: 'ReniArcade',
        ciudad: 'Puebla',
        fechaRegistro: new Date('2025-05-02T17:30:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Lucas Gabriel Aguilar',
        email: 'lucas.aguilar@nexusmail.com',
        telefono: '4443216549',
        gamerTag: 'LucasTurbo',
        ciudad: 'San Luis Potosí',
        fechaRegistro: new Date('2025-05-19T08:40:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Mariana Beatriz Flores',
        email: 'mariana.flores@nexusmail.com',
        telefono: '4498761234',
        gamerTag: 'MariGamerX',
        ciudad: 'Aguascalientes',
        fechaRegistro: new Date('2025-06-01T19:20:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Andrés Felipe Delgado',
        email: 'andres.delgado@nexusmail.com',
        telefono: '4435678901',
        gamerTag: 'AndyCyber',
        ciudad: 'Morelia',
        fechaRegistro: new Date('2025-06-15T10:10:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Lucía Fernanda Silva',
        email: 'lucia.silva@nexusmail.com',
        telefono: '4159871122',
        gamerTag: 'LucyHollow',
        ciudad: 'Dolores Hidalgo',
        fechaRegistro: new Date('2025-07-03T14:00:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Joaquín Rodrigo Ríos',
        email: 'joaquin.rios@nexusmail.com',
        telefono: '4621112233',
        gamerTag: 'JoacoDoom',
        ciudad: 'Irapuato',
        fechaRegistro: new Date('2025-07-20T20:15:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Ximena Valentina Reyes',
        email: 'ximena.reyes@nexusmail.com',
        telefono: '4427778899',
        gamerTag: 'XimePlayz',
        ciudad: 'Querétaro',
        fechaRegistro: new Date('2025-08-05T11:45:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Tomás Ignacio Paredes',
        email: 'tomas.paredes@nexusmail.com',
        telefono: '4776665544',
        gamerTag: 'TomyFC25',
        ciudad: 'León',
        fechaRegistro: new Date('2025-08-22T16:00:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Daniela Alejandra Vega',
        email: 'daniela.vega@nexusmail.com',
        telefono: '5522334455',
        gamerTag: 'DaniHorror',
        ciudad: 'Ciudad de México',
        fechaRegistro: new Date('2025-09-10T13:35:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Bruno Iván Santillán',
        email: 'bruno.santillan@nexusmail.com',
        telefono: '3344556677',
        gamerTag: 'BrunoSpartan',
        ciudad: 'Guadalajara',
        fechaRegistro: new Date('2025-09-28T09:50:00Z')
    },
    {
        _id: new ObjectId(),
        nombreCompleto: 'Regina Montserrat Peña',
        email: 'regina.pena@nexusmail.com',
        telefono: '4153339988',
        gamerTag: 'RegiSwitch',
        ciudad: 'San Miguel de Allende',
        fechaRegistro: new Date('2025-10-12T18:25:00Z')
    }
];

db.clientes.insertMany(clientesData);

// 5. Función auxiliar para construir pedidos con subdocumentos embebidos y totales consistentes
function crearPedido(clienteIdx, fechaIso, estado, metodoPago, itemsSpec) {
    const cli = clientesData[clienteIdx];
    const items = itemsSpec.map(spec => {
        const game = videojuegosData[spec.gameIdx];
        const subtotal = Number((spec.cantidad * game.precio).toFixed(2));
        return {
            videojuegoId: game._id.toHexString(),
            titulo: game.titulo,
            plataforma: game.plataforma,
            cantidad: spec.cantidad,
            precioUnitario: game.precio,
            subtotal: subtotal
        };
    });
    const total = Number(items.reduce((acc, item) => acc + item.subtotal, 0).toFixed(2));
    return {
        _id: new ObjectId(),
        clienteId: cli._id.toHexString(),
        clienteNombre: cli.nombreCompleto,
        clienteEmail: cli.email,
        fechaPedido: new Date(fechaIso),
        estado: estado,
        metodoPago: metodoPago,
        total: total,
        items: items
    };
}

// 20 pedidos con 1 a 3 ítems embebidos cada uno
const pedidosData = [
    crearPedido(0,  '2026-09-02T14:20:00Z', 'ENTREGADO',  'Tarjeta de Crédito', [ { gameIdx: 0, cantidad: 1 }, { gameIdx: 2, cantidad: 1 } ]),
    crearPedido(1,  '2026-09-05T18:45:00Z', 'ENTREGADO',  'PayPal',             [ { gameIdx: 1, cantidad: 1 }, { gameIdx: 7, cantidad: 1 }, { gameIdx: 12, cantidad: 1 } ]),
    crearPedido(2,  '2026-09-08T11:10:00Z', 'ENTREGADO',  'Transferencia SPEI', [ { gameIdx: 3, cantidad: 1 }, { gameIdx: 6, cantidad: 1 } ]),
    crearPedido(3,  '2026-09-12T16:30:00Z', 'ENTREGADO',  'Tarjeta de Débito',  [ { gameIdx: 8, cantidad: 1 } ]),
    crearPedido(4,  '2026-09-15T20:00:00Z', 'ENTREGADO',  'Tarjeta de Crédito', [ { gameIdx: 4, cantidad: 2 }, { gameIdx: 15, cantidad: 1 } ]),
    crearPedido(5,  '2026-09-19T13:15:00Z', 'ENTREGADO',  'PayPal',             [ { gameIdx: 1, cantidad: 1 }, { gameIdx: 16, cantidad: 1 } ]),
    crearPedido(6,  '2026-09-24T09:40:00Z', 'ENTREGADO',  'Tarjeta de Crédito', [ { gameIdx: 0, cantidad: 1 }, { gameIdx: 9, cantidad: 2 }, { gameIdx: 10, cantidad: 1 } ]),
    crearPedido(7,  '2026-09-29T17:50:00Z', 'CANCELADO',  'Tarjeta de Débito',  [ { gameIdx: 14, cantidad: 1 } ]),
    crearPedido(8,  '2026-10-03T12:05:00Z', 'ENTREGADO',  'Transferencia SPEI', [ { gameIdx: 13, cantidad: 1 }, { gameIdx: 14, cantidad: 1 } ]),
    crearPedido(9,  '2026-10-07T15:25:00Z', 'ENTREGADO',  'PayPal',             [ { gameIdx: 11, cantidad: 2 } ]),
    crearPedido(10, '2026-10-11T19:10:00Z', 'ENTREGADO',  'Tarjeta de Crédito', [ { gameIdx: 5, cantidad: 1 }, { gameIdx: 17, cantidad: 1 } ]),
    crearPedido(11, '2026-10-16T10:55:00Z', 'ENVIADO',    'Tarjeta de Débito',  [ { gameIdx: 6, cantidad: 1 }, { gameIdx: 9, cantidad: 1 } ]),
    crearPedido(12, '2026-10-21T21:30:00Z', 'ENVIADO',    'PayPal',             [ { gameIdx: 3, cantidad: 1 }, { gameIdx: 15, cantidad: 1 }, { gameIdx: 14, cantidad: 1 } ]),
    crearPedido(13, '2026-10-26T14:00:00Z', 'ENVIADO',    'Transferencia SPEI', [ { gameIdx: 9, cantidad: 3 } ]),
    crearPedido(14, '2026-11-01T16:45:00Z', 'PROCESANDO', 'Tarjeta de Crédito', [ { gameIdx: 10, cantidad: 1 }, { gameIdx: 18, cantidad: 1 } ]),
    crearPedido(15, '2026-11-06T11:30:00Z', 'PROCESANDO', 'PayPal',             [ { gameIdx: 7, cantidad: 1 }, { gameIdx: 12, cantidad: 2 } ]),
    crearPedido(16, '2026-11-12T18:15:00Z', 'PROCESANDO', 'Tarjeta de Débito',  [ { gameIdx: 11, cantidad: 1 }, { gameIdx: 2, cantidad: 1 } ]),
    crearPedido(17, '2026-11-18T13:50:00Z', 'PENDIENTE',  'Transferencia SPEI', [ { gameIdx: 18, cantidad: 1 } ]),
    crearPedido(18, '2026-11-25T15:05:00Z', 'PENDIENTE',  'Tarjeta de Crédito', [ { gameIdx: 4, cantidad: 1 }, { gameIdx: 5, cantidad: 1 }, { gameIdx: 14, cantidad: 1 } ]),
    crearPedido(19, '2026-12-01T17:40:00Z', 'PENDIENTE',  'PayPal',             [ { gameIdx: 1, cantidad: 1 }, { gameIdx: 8, cantidad: 1 } ])
];

db.pedidos.insertMany(pedidosData);

print('=== Inicializacion NexusGames completada ===');
print('videojuegos:', db.videojuegos.countDocuments());
print('clientes:   ', db.clientes.countDocuments());
print('pedidos:    ', db.pedidos.countDocuments());
