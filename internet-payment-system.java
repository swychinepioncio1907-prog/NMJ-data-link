// ==========================================
// INTERNET PAYMENT NOTIFICATION SYSTEM
// SINGLE FILE BACKEND
// FILE NAME: server.js
// ==========================================

// INSTALL FIRST:
// npm init -y
// npm install express mongoose cors dotenv

require('dotenv').config();

const express = require('express');
const mongoose = require('mongoose');
const cors = require('cors');

const app = express();

// ==========================================
// MIDDLEWARE
// ==========================================
app.use(cors());
app.use(express.json());

// ==========================================
// MONGODB CONNECTION
// ==========================================
mongoose.connect('mongodb://127.0.0.1:27017/internetSystem')
.then(() => console.log('MongoDB Connected'))
.catch(err => console.log(err));

// ==========================================
// SUBSCRIBER MODEL
// ==========================================
const subscriberSchema = new mongoose.Schema({
    fullName: String,
    accountNumber: String,
    address: String,
    monthlyBill: Number,

    paymentStatus: {
        type: String,
        default: 'UNPAID'
    },

    lastPaymentDate: Date
});

const Subscriber = mongoose.model('Subscriber', subscriberSchema);

// ==========================================
// CREATE SAMPLE SUBSCRIBER
// ==========================================
app.get('/create-subscriber', async (req, res) => {

    const newSubscriber = new Subscriber({
        fullName: 'Juan Dela Cruz',
        accountNumber: 'SUB-1001',
        address: 'Quezon City',
        monthlyBill: 1500
    });

    await newSubscriber.save();

    res.json({
        success: true,
        message: 'Sample subscriber created'
    });
});

// ==========================================
// PAYMENT WEBHOOK
// ==========================================
app.post('/payment-webhook', async (req, res) => {

    try {

        const {
            accountNumber,
            amount,
            paymentMethod,
            referenceNumber
        } = req.body;

        // FIND SUBSCRIBER
        const subscriber = await Subscriber.findOne({
            accountNumber
        });

        // CHECK IF EXISTS
        if (!subscriber) {

            return res.status(404).json({
                success: false,
                message: 'Subscriber not found'
            });
        }

        // UPDATE PAYMENT STATUS
        subscriber.paymentStatus = 'PAID';
        subscriber.lastPaymentDate = new Date();

        await subscriber.save();

        // MAIN NOTIFICATION
        console.log('\n==============================');
        console.log('PAYMENT RECEIVED');
        console.log('Subscriber:', subscriber.fullName);
        console.log('Account Number:', accountNumber);
        console.log('Amount Paid:', amount);
        console.log('Payment Method:', paymentMethod);
        console.log('Reference Number:', referenceNumber);
        console.log('STATUS: MONTHLY INTERNET SETTLED');
        console.log('==============================\n');

        // RESPONSE
        res.json({
            success: true,
            message: 'Payment received successfully',
            subscriber
        });

    } catch (error) {

        console.log(error);

        res.status(500).json({
            success: false,
            message: 'Server error'
        });
    }
});

// ==========================================
// VIEW ALL SUBSCRIBERS
// ==========================================
app.get('/subscribers', async (req, res) => {

    const subscribers = await Subscriber.find();

    res.json(subscribers);
});

// ==========================================
// SERVER START
// ==========================================
const PORT = 5000;

app.listen(PORT, () => {
    console.log(`Server running on port ${PORT}`);
});
